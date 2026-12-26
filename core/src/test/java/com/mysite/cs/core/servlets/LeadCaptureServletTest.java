package com.mysite.cs.core.servlets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(AemContextExtension.class)
class LeadCaptureServletTest {

    private final LeadCaptureServlet servlet = new LeadCaptureServlet();

    @Test
    void acceptsFormParameter(AemContext context) throws IOException {
        context.request().setContentType("application/x-www-form-urlencoded; charset=UTF-8");
        context.request().addRequestParameter("dataXml", "<lead>Test</lead>");
        assertSuccess(context);
    }

    @Test
    void acceptsRawBody(AemContext context) throws IOException {
        context.request().setContentType("application/json");
        context.request().setContent("{\"name\":\"Test\"}".getBytes(StandardCharsets.UTF_8));
        assertSuccess(context);
    }

    @Test
    void rejectsMissingFormField(AemContext context) throws IOException {
        context.request().setContentType("multipart/form-data; boundary=test");
        servlet.doPost(context.request(), context.response());
        assertEquals(400, context.response().getStatus());
    }

    @Test
    void rejectsBlankBody(AemContext context) throws IOException {
        context.request().setContentType("application/xml");
        context.request().setContent(" \n ".getBytes(StandardCharsets.UTF_8));
        servlet.doPost(context.request(), context.response());
        assertEquals(400, context.response().getStatus());
    }

    private void assertSuccess(AemContext context) throws IOException {
        servlet.doPost(context.request(), context.response());
        assertEquals(200, context.response().getStatus());
        assertEquals("{\"status\":\"success\"}", context.response().getOutputAsString());
    }
}
