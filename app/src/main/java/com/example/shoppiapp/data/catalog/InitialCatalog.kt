package com.example.shoppiapp.data.catalog

import com.example.shoppiapp.domain.model.Product
import com.example.shoppiapp.domain.model.ProductCategory

object InitialCatalog {
    val carouselAssetPaths: List<String> = listOf(
        "carrusel/promo.png",
        "carrusel/promo2.png",
        "carrusel/promo3.png",
        "carrusel/promo4.png"
    )

    val products: List<Product> = listOf(
        // Carnes (5)
        Product(
            id = "carne_pavo",
            name = "Pavo",
            category = ProductCategory.CARNES,
            priceCents = 489_00L,
            imageAssetPath = "productos/carnes/Pavo congelado.png"
        ),
        Product(
            id = "carne_pierna_cerdo",
            name = "Pierna de cerdo",
            category = ProductCategory.CARNES,
            priceCents = 345_00L,
            imageAssetPath = "productos/carnes/Pierna de cerdo.png"
        ),
        Product(
            id = "carne_lomo_cerdo",
            name = "Lomo de cerdo",
            category = ProductCategory.CARNES,
            priceCents = 298_00L,
            imageAssetPath = "productos/carnes/Lomo de cerdo.png"
        ),
        Product(
            id = "carne_bacalao",
            name = "Bacalao",
            category = ProductCategory.CARNES,
            priceCents = 420_00L,
            imageAssetPath = "productos/carnes/Filete de bacalao.png"
        ),
        Product(
            id = "carne_jamon",
            name = "Jamón",
            category = ProductCategory.CARNES,
            priceCents = 265_00L,
            imageAssetPath = "productos/carnes/Jamón glaseado.png"
        ),

        // Abarrotes (5)
        Product(
            id = "abarrotes_pasas",
            name = "Pasas",
            category = ProductCategory.ABARROTES,
            priceCents = 58_00L,
            imageAssetPath = "productos/abarrotes/Uva pasa.png"
        ),
        Product(
            id = "abarrotes_nuez",
            name = "Nuez",
            category = ProductCategory.ABARROTES,
            priceCents = 135_00L,
            imageAssetPath = "productos/abarrotes/Nuez entera.png"
        ),
        Product(
            id = "abarrotes_aceitunas",
            name = "Aceitunas",
            category = ProductCategory.ABARROTES,
            priceCents = 64_00L,
            imageAssetPath = "productos/abarrotes/Aceitunas verdes.png"
        ),
        Product(
            id = "abarrotes_pasta",
            name = "Pasta",
            category = ProductCategory.ABARROTES,
            priceCents = 32_00L,
            imageAssetPath = "productos/abarrotes/Pasta fusilli.png"
        ),
        Product(
            id = "abarrotes_pure_papa",
            name = "Puré de papa",
            category = ProductCategory.ABARROTES,
            priceCents = 48_00L,
            imageAssetPath = "productos/abarrotes/Puré de papa.png"
        ),

        // Panadería (5)
        Product(
            id = "panaderia_bunuelos",
            name = "Buñuelos",
            category = ProductCategory.PANADERIA,
            priceCents = 75_00L,
            imageAssetPath = "productos/panaderia/Buñuelo con azúcar.png"
        ),
        Product(
            id = "panaderia_polvorones",
            name = "Polvorones",
            category = ProductCategory.PANADERIA,
            priceCents = 82_00L,
            imageAssetPath = "productos/panaderia/Polvorones.png"
        ),
        Product(
            id = "panaderia_panettone",
            name = "Panettone",
            category = ProductCategory.PANADERIA,
            priceCents = 185_00L,
            imageAssetPath = "productos/panaderia/Pan con nueces.png"
        ),
        Product(
            id = "panaderia_pastel_frutas",
            name = "Pastel de frutas",
            category = ProductCategory.PANADERIA,
            priceCents = 210_00L,
            imageAssetPath = "productos/panaderia/Panqué de frutas.png"
        ),
        Product(
            id = "panaderia_galletas_jengibre",
            name = "Galletas de jengibre",
            category = ProductCategory.PANADERIA,
            priceCents = 95_00L,
            imageAssetPath = "productos/panaderia/Galletas de jengibre.png"
        ),

        // Bebidas (5)
        Product(
            id = "bebidas_sidra",
            name = "Sidra",
            category = ProductCategory.BEBIDAS,
            priceCents = 149_00L,
            imageAssetPath = "productos/bebidas/Sidra de manzana.png"
        ),
        Product(
            id = "bebidas_rompope",
            name = "Rompope",
            category = ProductCategory.BEBIDAS,
            priceCents = 178_00L,
            imageAssetPath = "productos/bebidas/Botella de rompope.png"
        ),
        Product(
            id = "bebidas_chocolate_mesa",
            name = "Chocolate de mesa",
            category = ProductCategory.BEBIDAS,
            priceCents = 88_00L,
            imageAssetPath = "productos/bebidas/Tableta de chocolate.png"
        ),
        Product(
            id = "bebidas_ponche_frutas",
            name = "Ponche de frutas",
            category = ProductCategory.BEBIDAS,
            priceCents = 92_00L,
            imageAssetPath = "productos/bebidas/Ponche de frutas.png"
        ),
        Product(
            id = "bebidas_jugo_manzana",
            name = "Jugo de manzana",
            category = ProductCategory.BEBIDAS,
            priceCents = 54_00L,
            imageAssetPath = "productos/bebidas/Jugo de manzana.png"
        ),

        // Desechables (5)
        Product(
            id = "desechables_servilletas",
            name = "Servilletas",
            category = ProductCategory.DESECHABLES,
            priceCents = 38_00L,
            imageAssetPath = "productos/desechables/Servilletas de papel.png"
        ),
        Product(
            id = "desechables_platos",
            name = "Platos desechables",
            category = ProductCategory.DESECHABLES,
            priceCents = 65_00L,
            imageAssetPath = "productos/desechables/Platos  desechables.png"
        ),
        Product(
            id = "desechables_vasos",
            name = "Vasos desechables",
            category = ProductCategory.DESECHABLES,
            priceCents = 52_00L,
            imageAssetPath = "productos/desechables/Vasos para fiesta.png"
        ),
        Product(
            id = "desechables_mantel",
            name = "Mantel desechable",
            category = ProductCategory.DESECHABLES,
            priceCents = 45_00L,
            imageAssetPath = "productos/desechables/Mantel decorativo.png"
        ),
        Product(
            id = "desechables_charolas",
            name = "Charolas de aluminio",
            category = ProductCategory.DESECHABLES,
            priceCents = 79_00L,
            imageAssetPath = "productos/desechables/Bandeja de aluminio.png"
        )
    )
}
