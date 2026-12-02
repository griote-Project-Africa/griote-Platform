package com.grioteproject.platform.depot.application;

import java.io.InputStream;

/** A proof's bytes with what the browser needs to show them. */
public record ProofDownload(String filename, String contentType, long size, InputStream content) {
}
