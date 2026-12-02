package com.grioteproject.platform.depot.application;

import java.io.InputStream;

/** A document's bytes with what the browser needs to save them under the right name. */
public record DocumentDownload(String filename, String contentType, long size, InputStream content) {
}
