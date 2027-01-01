import com.codelabs.platform.analytics.AnalyticsClient
import com.codelabs.platform.analytics.NoOpAnalytics
import com.codelabs.platform.analytics.ValidatingAnalyticsClient
import com.codelabs.platform.analytics.logPaywallView
import com.codelabs.platform.billing.EntitlementResolver
import com.codelabs.platform.billing.EntitlementScope
import com.codelabs.platform.billing.FeatureGrant
import com.codelabs.platform.billing.GrantState
import com.codelabs.platform.tools.ToolExecutor
import com.codelabs.platform.tools.ToolRequest
import com.codelabs.platform.tools.ToolState
import com.codelabs.platform.tools.ToolTrigger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Keeps the JVM examples in the README compiling against the published artifacts. */
class ReadmeExamplesTest {
    @Test fun resolvesFeatures() {
        val scope = EntitlementScope(applicationId = "com.example.editor", subject = "local")
        val features = EntitlementResolver.features(
            scope = scope,
            alwaysFree = setOf("edit"),
            grants = listOf(FeatureGrant(scope, setOf("export"), GrantState.VERIFIED)),
            trustedTimeMillis = null,
        )
        assertEquals(setOf("edit", "export"), features)
    }

    @Test fun reportsInvalidAnalyticsCalls() {
        val violations = mutableListOf<String>()
        val analytics: AnalyticsClient = ValidatingAnalyticsClient(
            delegate = NoOpAnalytics,
            onViolation = { message -> violations += message },
        )
        analytics.logPaywallView(entryPoint = "settings", feature = "export")
        assertTrue(violations.isEmpty())
        analytics.logScreen("")
        assertEquals(1, violations.size)
    }

    @Test fun runsUserTriggeredOperation() = runTest {
        val executor = ToolExecutor(parallelism = 2)
        val run = executor.start(
            scope = this,
            request = ToolRequest("example.com", ToolTrigger.USER),
            timeoutMillis = 5_000,
            permit = { host -> host.isNotBlank() },
            execute = { host -> host.length },
        )
        assertEquals(ToolState.Succeeded(11), run.state.first { it is ToolState.Terminal })
    }
}
