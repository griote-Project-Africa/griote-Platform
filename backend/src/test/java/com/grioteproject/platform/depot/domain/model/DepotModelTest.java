package com.grioteproject.platform.depot.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DepotModelTest {

    @Test
    @DisplayName("the extension of a document is its last suffix, lower case, or empty")
    void fileExtension() {
        assertThat(DepotDocument.builder().filename("Rapport.final.PDF").build().fileExtension()).isEqualTo("pdf");
        assertThat(DepotDocument.builder().filename("README").build().fileExtension()).isEmpty();
        assertThat(DepotDocument.builder().filename("trailing.").build().fileExtension()).isEmpty();
    }

    @Test
    @DisplayName("the total size adds up the documents that have a size")
    void totalSize() {
        Depot depot = Depot.builder().documents(List.of(
                DepotDocument.builder().fileSize(10L).build(),
                DepotDocument.builder().fileSize(null).build(),
                DepotDocument.builder().fileSize(5L).build())).build();

        assertThat(depot.totalSize()).isEqualTo(15);
    }

    @Test
    @DisplayName("documents, images, archives and light media are accepted; programs and unknown types are not")
    void acceptedTypes() {
        assertThat(DocumentTypes.accepts("application/pdf")).isTrue();
        assertThat(DocumentTypes.accepts("IMAGE/PNG")).isTrue();
        assertThat(DocumentTypes.accepts("text/plain; charset=utf-8")).isTrue();
        assertThat(DocumentTypes.accepts("application/x-msdownload")).isFalse();
        assertThat(DocumentTypes.accepts("text/html")).isFalse();
        assertThat(DocumentTypes.accepts(null)).isFalse();
    }
}
