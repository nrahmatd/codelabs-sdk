import com.codelabs.platform.ai.Accelerator
import com.codelabs.platform.billing.EntitlementResolver
import com.codelabs.platform.billing.EntitlementScope
import com.codelabs.platform.billing.FeatureGrant
import com.codelabs.platform.billing.GrantState
import com.codelabs.platform.tools.ToolExecutor
import com.codelabs.platform.tools.ToolRequest
import com.codelabs.platform.tools.ToolState
import com.codelabs.platform.tools.ToolTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StandaloneConsumerTest {
    @Test fun editorCanConsumePureArtifactsIndependently() {
        val scope = EntitlementScope("example.editor", "local")
        val grants = listOf(FeatureGrant(scope, setOf("export"), GrantState.VERIFIED))
        assertEquals(setOf("edit", "export"), EntitlementResolver.features(scope, setOf("edit"), grants, null))
        val wordCount = ToolExecutor().evaluateLocal(ToolRequest("a small note", ToolTrigger.USER)) {
            it.split(' ').size
        }
        assertEquals(ToolState.Succeeded(3), wordCount)
        assertEquals("CPU", Accelerator.CPU.name)
        assertThrows(ClassNotFoundException::class.java) {
            Class.forName("com.android.billingclient.api.BillingClient")
        }
        assertThrows(ClassNotFoundException::class.java) {
            Class.forName("com.google.ai.edge.litertlm.Engine")
        }
    }
}
