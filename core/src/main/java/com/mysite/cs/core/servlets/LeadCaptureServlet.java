package com.mysite.cs.core.servlets;

import java.io.IOException;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.servlet.Servlet;

import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = Servlet.class, property = {
        "sling.servlet.paths=/bin/poc/lead-submit",
        "sling.servlet.methods=POST",
        "sling.servlet.paths.strict:Boolean=true"
})
public class LeadCaptureServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LeadCaptureServlet.class);

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        String contentType = request.getContentType();
        String mediaType = contentType == null ? "" : contentType.split(";", 2)[0].trim().toLowerCase(Locale.ROOT);

        // Sling consumes form bodies during parameter parsing. Read each submission only once.
        String formData;
        if ("application/x-www-form-urlencoded".equals(mediaType) || "multipart/form-data".equals(mediaType)) {
            formData = request.getParameter("dataXml");
        } else {
            formData = request.getReader().lines().collect(Collectors.joining("\n"));
        }

        if (formData == null || formData.isBlank()) {
            response.sendError(SlingHttpServletResponse.SC_BAD_REQUEST, "Form data is missing");
            return;
        }

        LOG.info("Received lead form submission ({} characters)", formData.length());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(SlingHttpServletResponse.SC_OK);
        response.getWriter().write("{\"status\":\"success\"}");
    }
}
