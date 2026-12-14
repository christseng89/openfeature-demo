package com.example.featuredemo.feature;

public enum FeatureKey {
    SWIFT("swift", "SWIFT"),
    DOCUMENT_CHECKING("document-checking", "Document Checking"),
    EXTRACT_DOCUMENT_TEXTS("extract-document-texts", "Extract Document Texts");

    private final String key;
    private final String label;

    FeatureKey(String key, String label) {
        this.key = key;
        this.label = label;
    }

    public String key() { return key; }
    public String label() { return label; }
}
