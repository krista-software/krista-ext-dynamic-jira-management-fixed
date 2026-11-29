package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.support;

import app.krista.extension.authorization.MustAuthenticateException;
import app.krista.extension.authorization.MustAuthorizeException;
import app.krista.extension.executor.ExtensionResponse;
import app.krista.extension.executor.ExtensionResponse.Error.ExceptionType;
import app.krista.extension.executor.Invoker;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.ExtensionResponseFactory;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.catalog.extresp.TelemetryHelper;
import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.integration.JiraApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shared base for every Area in this extension. Owns the one {@code audited(...)} wrapper so each
 * {@code @CatalogRequest} method stays thin: validate -> call client/service -> transform -> build
 * response. MustAuthorize/MustAuthenticateException are re-thrown, never converted to a normal failure
 * response — the platform drives OAuth Interactive mode's sign-in popup from them.
 */
public abstract class AbstractJiraArea {

    protected static final String PREFIX = "jira";

    private static final Logger LOG = LoggerFactory.getLogger(AbstractJiraArea.class);

    protected final JiraApiClient client;
    protected final TelemetryHelper telemetry;
    protected final String invokerId;

    protected AbstractJiraArea(JiraApiClient client, TelemetryHelper telemetry, Invoker invoker) {
        this.client = client;
        this.telemetry = telemetry;
        this.invokerId = invoker.getInvokerId();
    }

    @FunctionalInterface
    protected interface CheckedSupplier<T> {
        T get() throws Exception;
    }

    protected ExtensionResponse audited(String name, CheckedSupplier<ExtensionResponse> action) {
        long t0 = telemetry.start(PREFIX + "." + name);
        LOG.info("Catalog '{}' started for invoker {}", name, invokerId);
        try {
            ExtensionResponse r = action.get();
            LOG.info("Catalog '{}' ok in {}ms for invoker {}", name, System.currentTimeMillis() - t0, invokerId);
            telemetry.recordSuccess(PREFIX + "." + name, t0);
            return r;
        } catch (MustAuthorizeException | MustAuthenticateException e) {
            LOG.info("Catalog '{}' requires authorization for invoker {}", name, invokerId);
            throw e; // never swallow — the platform drives the sign-in flow
        } catch (SecurityException e) {
            LOG.error("Catalog '{}' AUTH: {}", name, e.getMessage());
            telemetry.recordError(PREFIX + "." + name, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.AUTHENTICATION_ERROR);
        } catch (IllegalArgumentException e) {
            LOG.warn("Catalog '{}' INPUT: {}", name, e.getMessage());
            telemetry.recordError(PREFIX + "." + name, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.INPUT_ERROR);
        } catch (Exception e) {
            LOG.error("Catalog '{}' SYSTEM: {}", name, e.getMessage(), e);
            telemetry.recordError(PREFIX + "." + name, t0, e);
            return ExtensionResponseFactory.failure(e.getMessage(), ExceptionType.SYSTEM_ERROR);
        }
    }

    protected static Map<String, Object> out() {
        return new LinkedHashMap<>();
    }
}
