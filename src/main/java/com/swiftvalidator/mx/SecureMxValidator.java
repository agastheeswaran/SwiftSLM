package com.swiftvalidator.mx;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import javax.xml.parsers.DocumentBuilderFactory;
import org.xml.sax.ErrorHandler;

@Service
public class SecureMxValidator {

    public MxValidationResult validate(String xml, String xsd) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new SilentErrorHandler());
            Document document = builder.parse(new InputSource(new StringReader(xml)));
            String namespace = document.getDocumentElement().getNamespaceURI();
            if (xsd != null && !xsd.isBlank()) {
                SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                schemaFactory.newSchema(new StreamSource(new StringReader(xsd)))
                        .newValidator()
                        .validate(new StreamSource(new StringReader(xml)));
            }
            return new MxValidationResult(detectIdentifier(namespace), namespace, true, List.of());
        } catch (Exception ex) {
            List<String> errors = new ArrayList<>();
            errors.add(ex.getMessage());
            return new MxValidationResult(null, null, false, errors);
        }
    }

    private String detectIdentifier(String namespace) {
        if (namespace == null) {
            return null;
        }
        int index = namespace.lastIndexOf(':');
        return index >= 0 ? namespace.substring(index + 1) : namespace;
    }

    private static final class SilentErrorHandler implements ErrorHandler {
        @Override
        public void warning(SAXParseException exception) {
        }

        @Override
        public void error(SAXParseException exception) throws SAXParseException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXParseException {
            throw exception;
        }
    }
}
