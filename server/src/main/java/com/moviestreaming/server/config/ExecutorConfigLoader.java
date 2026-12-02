package com.moviestreaming.server.config;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads an {@code executors.xml} file (JDK DOM parser only - no extra
 * dependency) from the filesystem, not the classpath. The point of
 * externalizing it is so an operator can edit pool sizes and restart the
 * JVM without rebuilding/repackaging the jar - a classpath resource would
 * defeat that, since it gets baked into the jar at build time.
 */
public final class ExecutorConfigLoader {

    private ExecutorConfigLoader() {
    }

    public static List<ExecutorConfig> loadFromFile(Path path) {
        if (!Files.isReadable(path)) {
            throw new IllegalStateException("Executor config not found or not readable: " + path.toAbsolutePath());
        }
        try (InputStream in = Files.newInputStream(path)) {
            return parse(in, path.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load executor config from " + path.toAbsolutePath(), e);
        }
    }

    private static List<ExecutorConfig> parse(InputStream in, String sourceDescription) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(in);

            NodeList nodes = doc.getElementsByTagName("executor");
            List<ExecutorConfig> configs = new ArrayList<>();
            for (int i = 0; i < nodes.getLength(); i++) {
                Element el = (Element) nodes.item(i);
                configs.add(new ExecutorConfig(
                        requireAttr(el, "name"),
                        intAttr(el, "corePoolSize", 1),
                        intAttr(el, "maxPoolSize", 4),
                        intAttr(el, "maxAllowed", 16),
                        intAttr(el, "queueCapacity", 100),
                        intAttr(el, "keepAliveSeconds", 60)));
            }
            if (configs.isEmpty()) {
                throw new IllegalStateException("No <executor> entries found in " + sourceDescription);
            }
            return configs;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse executor config from " + sourceDescription, e);
        }
    }

    private static String requireAttr(Element el, String attr) {
        String value = el.getAttribute(attr);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("<executor> is missing required attribute: " + attr);
        }
        return value;
    }

    private static int intAttr(Element el, String attr, int fallback) {
        String value = el.getAttribute(attr);
        return (value == null || value.isBlank()) ? fallback : Integer.parseInt(value);
    }
}
