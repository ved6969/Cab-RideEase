package com.rideease.repository;

import com.rideease.model.Catalog;

public interface CatalogRepository {
    Catalog load();
    void save(Catalog catalog);
    void update(java.util.function.UnaryOperator<Catalog> edit);
}
