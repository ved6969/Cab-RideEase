package com.rideease.repository;

import com.rideease.enums.Role;
import com.rideease.exception.InvalidUserException;
import com.rideease.model.User;
import com.rideease.util.PasswordHash;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class FileUserRepository extends LocalFile<List<FileUserRepository.Profile>> implements UserRepository {
    // Legacy profiles have no credential. They can never be used for login.
    record Profile(User user, Optional<PasswordHash> credential) {}

    public FileUserRepository() {
        this(DEFAULT_DIRECTORY);
    }

    public FileUserRepository(Path directory) {
        super(directory, "profiles", 2);
    }

    @Override
    public List<User> findAll() {
        return read().stream().map(Profile::user).toList();
    }

    @Override
    public Optional<Account> findAccountByEmail(String email) {
        String address = email.strip();
        return read().stream()
                .filter(p -> p.user().email().equalsIgnoreCase(address))
                .findFirst()
                .flatMap(p -> p.credential().map(hash -> new Account(p.user(), hash)));
    }

    @Override
    public void register(Account account) {
        insert(new Profile(account.user(), Optional.of(account.credential())));
    }

    @Override
    public void save(User user) {
        insert(new Profile(user, Optional.empty()));
    }

    private void insert(Profile profile) {
        change(profiles -> {
            User user = profile.user();
            for (Profile current : profiles) {
                if (current.user().email().equalsIgnoreCase(user.email())) {
                    throw new InvalidUserException("Email address is already registered.");
                }
                if (current.user().id() == user.id()) {
                    throw new InvalidUserException("Profile ID is already in use.");
                }
                if (user.role() == Role.ADMIN && profile.credential().isPresent()
                        && current.user().role() == Role.ADMIN && current.credential().isPresent()) {
                    throw new InvalidUserException("An administrator has already been configured.");
                }
            }
            var result = new ArrayList<>(profiles);
            result.add(profile);
            return result;
        });
    }

    @Override
    public void update(User user) {
        change(profiles -> {
            var result = new ArrayList<>(profiles);
            int index = -1;
            for (int i = 0; i < profiles.size(); i++) {
                User current = profiles.get(i).user();
                if (current.id() == user.id()) {
                    if (current.role() != user.role()) {
                        throw new InvalidUserException("Profile roles cannot be changed.");
                    }
                    index = i;
                } else if (current.email().equalsIgnoreCase(user.email())) {
                    throw new InvalidUserException("Email address is already registered.");
                }
            }
            if (index < 0) {
                throw new InvalidUserException("Profile does not exist.");
            }
            result.set(index, new Profile(user, profiles.get(index).credential()));
            return result;
        });
    }

    @Override
    List<Profile> initialData() {
        return List.of();
    }

    @Override
    List<Profile> decodeLegacy(String header, DataInputStream input) throws IOException {
        if (!header.equals("RideEase/profiles/1")) {
            return super.decodeLegacy(header, input);
        }
        return Fields.readList(input, in -> new Profile(Fields.readUser(in), Optional.empty()));
    }

    @Override
    List<Profile> decode(DataInputStream input) throws IOException {
        return Fields.readList(input, in -> {
            User user = Fields.readUser(in);
            Optional<PasswordHash> hash = in.readBoolean()
                    ? Optional.of(PasswordHash.decode(in.readNBytes(PasswordHash.ENCODED_BYTES)))
                    : Optional.empty();
            return new Profile(user, hash);
        });
    }

    @Override
    void encode(DataOutputStream output, List<Profile> data) throws IOException {
        Fields.writeList(output, data, (out, profile) -> {
            Fields.writeUser(out, profile.user());
            out.writeBoolean(profile.credential().isPresent());
            if (profile.credential().isPresent()) {
                out.write(profile.credential().get().encode());
            }
        });
    }
}
