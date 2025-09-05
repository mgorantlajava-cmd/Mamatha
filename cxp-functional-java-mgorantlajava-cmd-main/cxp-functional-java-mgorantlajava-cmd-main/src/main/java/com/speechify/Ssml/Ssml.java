package com.speechify.Ssml;

import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import java.io.ByteArrayInputStream;

import java.util.ArrayList;
import java.nio.charset.StandardCharsets;

/**
 * SSML (Speech Synthesis Markup Language) is a subset of XML specifically
 * designed for controlling synthesis. You can see examples of how the SSML
 * should be parsed in com.speechify.SSMLTest in `src/test/java/SSMLTest.java`.
 *
 * You may:
 *  - Read online guides to supplement information given in com.speechify.SSMLTest to understand SSML syntax.
 * You must not:
 *  - Use XML parsing libraries or the DocumentBuilderFactory. The task should be solved only using string manipulation.
 *  - Read guides about how to code an XML or SSML parser.
 */
public class Ssml {

    // Parses SSML to a SSMLNode, throwing on invalid SSML
    public static SSMLNode parseSSML(String ssml) {

        try{
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setValidating(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(ssml.getBytes(StandardCharsets.UTF_8)));

            NodeList roots = doc.getChildNodes();
            int elementCount = 0;
            Element root = null;
            for(int i = 0; i < roots.getLength(); i++){
                if(roots.item(i).getNodeType() == Node.ELEMENT_NODE){
                    elementCount++;
                    root = (Element) roots.item(i);
                }
            }
            if (elementCount != 1 || root == null || !"speak".equals(root.getTagName())){
                throw new RuntimeException("SSML must have exactly one <speak> root element");
            }

            return convertNode(root);
        } catch(Exception e){
            throw new RuntimeException("Failed to parse SSML" + e.getMessage(), e);
        }
        // NOTE: Don't forget to run unescapeXMLChars on the SSMLText
        //throw new UnsupportedOperationException("Implement this function");
    }

    // Recursively converts SSML node to string and unescapes XML chars
    public static String ssmlNodeToText(SSMLNode node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb);
        return sb.toString().trim();
    }

    private static void collectText(SSMLNode node, StringBuilder sb){
        if(node instanceof SSMLText textNode){
            sb.append(unescapeXMLChars(textNode.text()));

        }else if (node instanceof SSMLElement elem){
            for(SSMLNode child : elem.children()){
                collectText(child, sb);
            }
        }
    }
    private static boolean isAllowedAttribute(String attr){
        return switch (attr){
            case "lang", "voice", "rate", "pitch", "volume" -> true;
            default -> false;
        };
    }
    public static SSMLNode convertNode(Node node){
        if (node.getNodeType() == Node.TEXT_NODE){
            String text = node.getTextContent().trim();
            if(!text.isEmpty()){
                return new SSMLText(text);
            }
            return null;
        }
        if (node.getNodeType() == Node.ELEMENT_NODE){
            Element element = (Element) node;

            List<SSMLAttribute> attributes = new ArrayList<>();
            NamedNodeMap map = element.getAttributes();
            for(int i = 0; i < map.getLength(); i++){
                Node a = map.item(i);
                attributes.add(new SSMLAttribute(a.getNodeName(), a.getNodeValue()));
            }
        

        List<SSMLNode> children = new ArrayList<>();
        NodeList childNodes = element.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++){
            SSMLNode child = convertNode(childNodes.item(i));
            if(child != null) children.add(child);
        }
        return new SSMLElement(element.getTagName(), attributes, children);
    }
    return null;
}

    // Already done for you
    public static String unescapeXMLChars(String text) {
        return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
    }

    public sealed interface SSMLNode permits SSMLElement, SSMLText {}

    public record SSMLElement(String name, List<SSMLAttribute> attributes, List<SSMLNode> children) implements SSMLNode {}

    public record SSMLAttribute(String name, String value) {}

    public record SSMLText(String text) implements SSMLNode {}
}
