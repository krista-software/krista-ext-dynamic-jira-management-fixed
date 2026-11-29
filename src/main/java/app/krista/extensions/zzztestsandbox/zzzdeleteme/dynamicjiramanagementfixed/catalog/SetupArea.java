package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog;

import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.Invoker;
import app.krista.extension.impl.anno.Attribute;
import app.krista.extension.impl.anno.CatalogRequest;
import app.krista.extension.impl.anno.Domain;
import app.krista.extension.impl.anno.Field;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support.AbstractJiraArea;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;

import javax.inject.Inject;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.util.Map;

/** Standard connectivity area — Test Connection + Health Check (github/servicetrade pattern). */
@Domain(id = "catEntryDomain_a11bb761-5f94-4d6f-86d5-d77e9cb47046",
        name = "ZZZ Delete Me",
        ecosystemId = "catEntryEcosystem_7b848154-eb50-4796-a8c3-4fa51c868c61",
        ecosystemName = "ZZZ Test Sandbox",
        ecosystemVersion = "08ba9a5a-5911-478f-a9fb-c81419fbf5e7")
public class SetupArea extends AbstractJiraArea {

    @Inject
    public SetupArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        super(client, telemetry, invoker);
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0001-4a11-9c01-000000000001",
            name = "Test Connection",
            description = "Validate connectivity and authentication against Jira.",
            area = "SetUp",
            type = CatalogRequest.Type.QUERY_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Success", required = false)
    @Field.Text(name = "Message", required = false)
    public ExtensionResponse testConnection() {
        return audited("TestConnection", () -> {
            Map<String, Object> out = out();
            try {
                client.getObject("/myself");
                out.put("Success", true);
                out.put("Message", "Connected to Jira.");
            } catch (Exception e) {
                out.put("Success", false);
                out.put("Message", e.getMessage());
            }
            return ExtensionResponseFactory.ok(out);
        });
    }

    @CatalogRequest(
            id = "localDomainRequest_7a1e2b3c-0001-4a11-9c01-000000000002",
            name = "Health Check",
            description = "Check extension and Jira connectivity health.",
            area = "SetUp",
            type = CatalogRequest.Type.CHANGE_SYSTEM,
            tool = true)
    @Field.Boolean(name = "Is Healthy", required = false)
    @Field(name = "Heap Used MB", type = "Number", required = false,
            attributes = {@Attribute(name = "visualWidth", value = "S")}, options = {})
    @Field.Text(name = "Details", required = false)
    public ExtensionResponse healthCheck() {
        return audited("HealthCheck", () -> {
            Map<String, Object> out = out();
            MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
            long heapUsedMb = memBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
            boolean healthy;
            String details;
            try {
                client.getObject("/myself");
                healthy = true;
                details = "OK";
            } catch (Exception e) {
                healthy = false;
                details = "Jira connectivity check failed: " + e.getMessage();
            }
            out.put("Is Healthy", healthy);
            out.put("Heap Used MB", (double) heapUsedMb);
            out.put("Details", details);
            return ExtensionResponseFactory.ok(out);
        });
    }
}
