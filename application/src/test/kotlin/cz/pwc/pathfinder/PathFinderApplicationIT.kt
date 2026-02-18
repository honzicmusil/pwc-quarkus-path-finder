package cz.pwc.pathfinder

import io.quarkus.test.junit.QuarkusTest
import org.junit.jupiter.api.Test
import kotlin.test.assertTrue

@QuarkusTest
class PathFinderApplicationIT {
    @Test
    fun `should start application context`() {
        assertTrue(true, "Application context have started successfully")
    }
}
