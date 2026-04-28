package com.protennis.store.common.config;

import com.protennis.store.modules.product.model.Category;
import com.protennis.store.modules.product.model.Product;
import com.protennis.store.modules.product.model.ProductImage;
import com.protennis.store.modules.product.repository.CategoryRepository;
import com.protennis.store.modules.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {

        if (categoryRepository.count() > 0) {
            log.info("Data already initialized");
            return;
        }

        log.info("Initializing categories and products...");

        File uploadDir = new File("uploads");
        if (!uploadDir.exists()) uploadDir.mkdirs();

        // Категории
        Category rackets = categoryRepository.save(Category.builder().name("Основания").build());
        Category rubbers = categoryRepository.save(Category.builder().name("Накладки").build());
        Category shoes = categoryRepository.save(Category.builder().name("Кроссовки").build());
        Category balls = categoryRepository.save(Category.builder().name("Мячи").build());
        Category glue = categoryRepository.save(Category.builder().name("Клей").build());

        // Продукты с фото и характеристиками
        Product viscaria = Product.builder()
                .name("Butterfly Viscaria")
                .description("Легендарное основание от Butterfly. Сочетание отличного контроля и высокой скорости. Идеально для атакующего стиля игры.")
                .brand("Butterfly")
                .price(BigDecimal.valueOf(15000))
                .stock(10)
                .category(rackets)
                .specifications(Map.of(
                        "Скорость", "Высокая",
                        "Контроль", "Средний",
                        "Тип", "Атакующий"
                ))
                .build();
        addImage(viscaria, "viscaria.png", uploadDir);
        addImage(viscaria, "butterfly_viscaria.png", uploadDir);
        productRepository.save(viscaria);

        Product hurricane = Product.builder()
                .name("DHS Hurricane 3")
                .description("Накладка от DHS с липким верхним слоем для мощных вращений. Используется профессиональными игроками.")
                .brand("DHS")
                .price(BigDecimal.valueOf(4000))
                .stock(20)
                .category(rubbers)
                .specifications(Map.of(
                        "Толщина", "2.1 мм",
                        "Цвет", "Красный, Чёрный",
                        "Тип", "Липкий"
                ))
                .build();
        addImage(hurricane, "DHS Hurricane 3.webp", uploadDir);
        addImage(hurricane, "DHS Hurricane 34.webp", uploadDir);
        productRepository.save(hurricane);

        Product asics = Product.builder()
                .name("Asics Gel Blade")
                .description("Профессиональные кроссовки для настольного тенниса. Отличная амортизация и боковая поддержка.")
                .brand("Asics")
                .price(BigDecimal.valueOf(12000))
                .stock(5)
                .category(shoes)
                .specifications(Map.of(
                        "Размеры", "42, 43, 44, 45",
                        "Цвет", "Синий, Белый",
                        "Материал", "Сетка + Искусственная кожа"
                ))
                .build();
        addImage(asics, "Asics Gel Blade.webp", uploadDir);
        addImage(asics, "Asics Gel Blade1.webp", uploadDir);
        productRepository.save(asics);

        Product dhsBalls = Product.builder()
                .name("DHS 3-star balls")
                .description("Мячи премиум-класса 3 звезды. Используются на международных соревнованиях.")
                .brand("DHS")
                .price(BigDecimal.valueOf(1000))
                .stock(50)
                .category(balls)
                .specifications(Map.of(
                        "Количество", "6 шт в упаковке",
                        "Цвет", "Белый",
                        "Класс", "3 звезды"
                ))
                .build();
        addImage(dhsBalls, "DHS 3-star balls .webp", uploadDir);
        addImage(dhsBalls, "DHS 3-star balls 2.webp", uploadDir);
        productRepository.save(dhsBalls);

        Product chack = Product.builder()
                .name("Butterfly Free Chack")
                .description("Профессиональный клей для накладок. Обеспечивает прочное сцепление и легко снимается.")
                .brand("Butterfly")
                .price(BigDecimal.valueOf(1500))
                .stock(15)
                .category(glue)
                .specifications(Map.of(
                        "Объём", "90 мл",
                        "Тип", "На водной основе"
                ))
                .build();
        addImage(chack, "Butterfly Free Chack.webp", uploadDir);
        addImage(chack, "Butterfly Free Chack2.webp", uploadDir);
        productRepository.save(chack);

        log.info("Data initialization completed with images and specifications");
    }

    private void addImage(Product product, String fileName, File uploadDir) {
        try {
            Path source = Path.of("uploads", fileName);
            Path target = Path.of(uploadDir.getPath(), fileName);

            if (Files.exists(source) && !Files.exists(target)) {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }

            ProductImage image = ProductImage.builder()
                    .url("/uploads/" + fileName)
                    .product(product)
                    .build();
            product.getImages().add(image);
        } catch (Exception e) {
            log.warn("Could not load image {}: {}", fileName, e.getMessage());
        }
    }
}