package io.github.joaomcl.boks2d

import io.github.joaomcl.boks2d.core.*
import io.github.joaomcl.boks2d.math.Vec2
import io.github.joaomcl.boks2d.shapes.*
import kotlin.test.*

/**
 * Physics integration test equivalent to Box2D's HelloWorld test.
 * This test validates that the physics simulation works correctly end-to-end.
 */
class PhysicsTest {

    @Test
    fun testHelloWorld() {
        // Criar mundo com gravidade (equivalente ao HelloWorld do Box2D)
        val world = World(WorldDef(gravity = Vec2(0f, -10f)))

        // Ground estático em y = -10, altura 10 (topo em y = 0)
        val ground = world.createBody(
            BodyDef(
                type = BodyType.Static,
                position = Vec2(0f, -10f)
            )
        )
        ground.createPolygonShape(ShapeDef(), Polygon.makeBox(50f, 10f))

        // Caixa dinâmica em y = 4
        val box = world.createBody(
            BodyDef(
                type = BodyType.Dynamic,
                position = Vec2(0f, 4f)
            )
        )
        box.createPolygonShape(
            ShapeDef(density = 1f, friction = 0.3f),
            Polygon.makeBox(1f, 1f)
        )

        // Simular 90 steps (1.5 segundos)
        repeat(90) {
            world.step(1f / 60f, 4)
        }

        // Verificar posição final (caixa deve repousar sobre o ground)
        // Ground topo em y=0, caixa altura 1, então centro em y=1
        val pos = box.position
        assertEquals(0f, pos.x, 0.01f)
        assertEquals(1f, pos.y, 0.01f)
        assertEquals(0f, box.angle, 0.01f)

        world.destroy()
    }
}
