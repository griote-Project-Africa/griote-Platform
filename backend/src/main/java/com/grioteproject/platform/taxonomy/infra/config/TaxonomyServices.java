package com.grioteproject.platform.taxonomy.infra.config;

import com.grioteproject.platform.shared.config.TransactionalServices;
import com.grioteproject.platform.taxonomy.application.TaxonomyService;
import com.grioteproject.platform.taxonomy.application.TaxonomyServiceImpl;
import com.grioteproject.platform.taxonomy.domain.port.CategoryStore;
import com.grioteproject.platform.taxonomy.domain.port.TagStore;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TaxonomyServices {

    private final TransactionalServices transactional;

    public TaxonomyServices(TransactionalServices transactional) {
        this.transactional = transactional;
    }

    @Bean
    TaxonomyService taxonomyService(CategoryStore categories, TagStore tags) {
        return transactional.wrap(TaxonomyService.class, new TaxonomyServiceImpl(categories, tags));
    }
}
