package io.github.vvalotto.claudedevkit;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/** Lectura de XML sin entidades externas. */
public final class Xml {

    private Xml() {}

    /**
     * Lee un documento.
     *
     * @param text contenido
     * @param source nombre que se muestra si no es válido
     * @return el elemento raíz
     */
    public static Element parse(String text, String source) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(null);
            return builder.parse(new InputSource(new StringReader(text))).getDocumentElement();
        } catch (SAXException | IOException | ParserConfigurationException error) {
            throw new KitException(source + " no es un XML válido: " + error.getMessage(), error);
        }
    }

    /**
     * Busca elementos en cualquier nivel.
     *
     * @param parent dónde buscar
     * @param name nombre del elemento
     * @return los elementos, en orden
     */
    public static List<Element> descendants(Element parent, String name) {
        return elements(parent.getElementsByTagName(name)).toList();
    }

    /**
     * Busca elementos hijos directos.
     *
     * @param parent dónde buscar
     * @param name nombre del elemento
     * @return los elementos, en orden
     */
    public static List<Element> children(Element parent, String name) {
        return elements(parent.getChildNodes())
                .filter(child -> child.getTagName().equals(name))
                .toList();
    }

    private static Stream<Element> elements(NodeList nodes) {
        return IntStream.range(0, nodes.getLength())
                .mapToObj(nodes::item)
                .filter(Element.class::isInstance)
                .map(Element.class::cast);
    }
}
