package com.grioteproject.platform.site.application;

import java.util.Map;

/** The editable values of the public site. */
public interface SiteContentService {

    Map<String, String> listEntries();

    /** Applies the changes and returns every changed value as it now stands. */
    Map<String, String> apply(SiteChanges changes, Long adminId);
}
