package edu.sst.peertutoringexchange.service;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** Tags are stored trimmed and lower-case so that "Java" and "java" match the same records. */
final class Tags {

    private Tags() {
    }

    static String normalize(String tag) {
        return tag == null ? null : tag.trim().toLowerCase(Locale.ROOT);
    }

    static Set<String> normalize(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) {
            tags.stream().map(Tags::normalize).filter(t -> !t.isEmpty()).forEach(result::add);
        }
        return result;
    }
}
