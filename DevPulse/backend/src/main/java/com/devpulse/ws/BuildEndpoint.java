package com.devpulse.ws;

import com.devpulse.dto.BuildRequest;
import com.devpulse.model.Build;
import com.devpulse.model.BuildStatus;
import com.devpulse.service.BuildService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.springframework.xml.transform.StringResult;
import org.springframework.xml.transform.TransformerObjectSupport;

import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import java.time.LocalDateTime;

@Endpoint
public class BuildEndpoint extends TransformerObjectSupport {

    private static final String NAMESPACE = "http://devpulse.com/builds";
    private final BuildService buildService;

    public BuildEndpoint(BuildService buildService) {
        this.buildService = buildService;
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "CreateBuildRequest")
    @ResponsePayload
    public Source createBuild(@RequestPayload Source source) throws Exception {
        Document document = ((DOMSource) source).getNode().getOwnerDocument();
        Element root = document.getDocumentElement();

        String pipeline = text(root, "pipelineName", "soap-pipeline");
        String engineer = text(root, "engineerName", "SOAP Engineer");
        String branch = text(root, "branch", "main");
        String commit = text(root, "commitHash", "soap-demo");
        String status = text(root, "status", "SUCCESS");
        long duration = Long.parseLong(text(root, "durationSeconds", "60"));

        Build saved = buildService.createBuild(new BuildRequest(
                pipeline, engineer, branch, commit,
                BuildStatus.valueOf(status), duration,
                LocalDateTime.now(), LocalDateTime.now()
        ));

        StringResult result = new StringResult();
        result.setResult(
                "<CreateBuildResponse xmlns=\"" + NAMESPACE + "\">" +
                "<buildId>" + saved.getId() + "</buildId>" +
                "<status>ACCEPTED</status>" +
                "</CreateBuildResponse>"
        );
        return result.getSource();
    }

    private String text(Element root, String tag, String fallback) {
        var nodes = root.getElementsByTagNameNS("*", tag);
        if (nodes.getLength() == 0) return fallback;
        String value = nodes.item(0).getTextContent();
        return value == null || value.isBlank() ? fallback : value;
    }
}
