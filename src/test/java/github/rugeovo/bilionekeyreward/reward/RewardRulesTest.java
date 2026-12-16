package github.rugeovo.bilionekeyreward.reward;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RewardRulesTest {
    private final RewardRules rules = new RewardRules(true, 2, false, true, true);

    @Test void onlyFirstFailedConditionIsReported() {
        var video = new JsonObject();
        video.addProperty("attention", false);
        video.addProperty("coin", 1);
        video.addProperty("dislike", true);
        video.addProperty("favorite", false);
        video.addProperty("like", false);
        assertEquals("attention", rules.denialFor(video));
        video.addProperty("attention", true);
        assertEquals("coin", rules.denialFor(video));
        video.addProperty("coin", 2);
        assertEquals("dislike", rules.denialFor(video));
        video.addProperty("dislike", false);
        assertEquals("favorite", rules.denialFor(video));
        video.addProperty("favorite", true);
        assertEquals("like", rules.denialFor(video));
        video.addProperty("like", true);
        assertNull(rules.denialFor(video));
        video.addProperty("coin", 3);
        assertNull(rules.denialFor(video));
    }
}
