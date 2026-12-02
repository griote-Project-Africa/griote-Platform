package com.grioteproject.platform.depot.application;

import com.grioteproject.platform.depot.domain.model.DepotDocument;

import java.util.List;

/** The documents of a depot, and whether it is published: that decides which link each one gets. */
public record DocumentList(boolean depotPublished, List<DepotDocument> documents) {
}
