package malte0811.ferritecore.impl;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModelSidesImplTest {
    private static final BakedQuad QUAD = new BakedQuad(new int[32], 0, Direction.UP, null, true);

    private static Map<Direction, List<BakedQuad>> makeEmptySides() {
        Map<Direction, List<BakedQuad>> sides = new EnumMap<>(Direction.class);
        for (Direction side : Direction.values()) {
            sides.put(side, new ArrayList<>());
        }
        return sides;
    }

    // List.copyOf only returns the same instance for lists that are already minimal
    private static void assertMinimized(List<BakedQuad> quads) {
        Assertions.assertSame(quads, List.copyOf(quads));
    }

    @Test
    public void testSomeQuads() {
        var sides = makeEmptySides();
        sides.get(Direction.UP).add(QUAD);
        var originalLists = new EnumMap<>(sides);
        var minimized = ModelSidesImpl.minimizeCulled(sides);
        Assertions.assertEquals(sides, minimized);
        for (Direction side : Direction.values()) {
            assertMinimized(minimized.get(side));
            // The input is not modified, vanilla allows a builder to be used for multiple models
            Assertions.assertSame(originalLists.get(side), sides.get(side));
        }
    }

    @Test
    public void testUnculled() {
        List<BakedQuad> quads = new ArrayList<>(List.of(QUAD, QUAD));
        var minimized = ModelSidesImpl.minimizeUnculled(quads);
        Assertions.assertEquals(quads, minimized);
        assertMinimized(minimized);
        Assertions.assertSame(
                ModelSidesImpl.minimizeUnculled(new ArrayList<>()), ModelSidesImpl.minimizeUnculled(new ArrayList<>())
        );
    }

    @Test
    public void testNoQuadsUsesSingleton() {
        var minimized = ModelSidesImpl.minimizeCulled(makeEmptySides());
        Assertions.assertEquals(makeEmptySides(), minimized);
        Assertions.assertSame(minimized, ModelSidesImpl.minimizeCulled(makeEmptySides()));
        // Forge calls multiple constructors for some models, so the result can be used as an input again
        Assertions.assertSame(minimized, ModelSidesImpl.minimizeCulled(minimized));
    }

    @Test
    public void testImmutableInput() {
        var sides = makeEmptySides();
        sides.get(Direction.UP).add(QUAD);
        Assertions.assertEquals(sides, ModelSidesImpl.minimizeCulled(ImmutableMap.copyOf(sides)));
    }

    @Test
    public void testMissingSides() {
        Assertions.assertEquals(Map.of(), ModelSidesImpl.minimizeCulled(Map.of()));
        var onlyUp = Map.of(Direction.UP, List.of(QUAD));
        Assertions.assertEquals(onlyUp, ModelSidesImpl.minimizeCulled(onlyUp));
        var onlyUpEmpty = Map.of(Direction.UP, List.<BakedQuad>of());
        Assertions.assertEquals(onlyUpEmpty, ModelSidesImpl.minimizeCulled(onlyUpEmpty));
    }
}
