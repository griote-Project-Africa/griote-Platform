package com.grioteproject.platform.taxonomy.infra.bootstrap;

import com.grioteproject.platform.shared.util.Slugs;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;
import com.grioteproject.platform.taxonomy.domain.model.Category;
import com.grioteproject.platform.taxonomy.domain.model.Tag;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The categories and tags every installation starts with. Idempotent: what an admin renamed or
 * deleted afterwards is not put back, because a name that exists is skipped, never overwritten.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.seed-taxonomy", havingValue = "true", matchIfMissing = true)
class TaxonomySeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(TaxonomySeeder.class);

    /** Thematic domains shared by theses and blog posts: a thesis adds its level and discipline, a post its kind. */
    private static final List<Category> CATEGORIES = List.of(
            category("Droit et sciences politiques", "Droit, institutions, relations internationales"),
            category("Économie et gestion", "Économie, finance, management, entrepreneuriat"),
            category("Sciences humaines et sociales", "Sociologie, anthropologie, psychologie, géographie"),
            category("Lettres, langues et arts", "Littérature, linguistique, arts et communication"),
            category("Histoire et patrimoine", "Histoire, archéologie, cultures et traditions"),
            category("Sciences et technologies", "Mathématiques, physique, informatique, ingénierie"),
            category("Santé et sciences de la vie", "Médecine, biologie, agronomie, environnement"),
            category("Éducation et formation", "Pédagogie, sciences de l'éducation, formation professionnelle"));

    private static final List<Tag> TAGS = List.of("Afrique", "Tradition", "Moderne", "Éducation", "Culture",
            "Innovation", "Jeunesse").stream().map(name -> Tag.builder().name(name).slug(Slugs.from(name)).build()).toList();

    private final TaxonomyService taxonomy;

    TaxonomySeeder(TaxonomyService taxonomy) {
        this.taxonomy = taxonomy;
    }

    @Override
    public void run(String... args) {
        int created = taxonomy.ensure(CATEGORIES, TAGS);
        if (created > 0) log.info("Seeded {} categories and tags", created);
    }

    private static Category category(String name, String description) {
        return Category.builder().name(name).slug(Slugs.from(name)).description(description).build();
    }
}
