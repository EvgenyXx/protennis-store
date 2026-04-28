package com.protennis.store.modules.product.api;

public final class ProductApi {

    private ProductApi() {
    }

    public static final String BASE_PATH = "/api/v1/products";
    public static final String ID_PATH = "/{productId}";  // ✅ поменял id → productId

    public static final String PRODUCT_ID_PATH = "/{productId}";
    public static final String IMAGE_ID = "/images/{imageId}";
    public static final String DELETE_IMAGE = ID_PATH + IMAGE_ID;

    public static final String SEARCH_PATH = "/search";
}