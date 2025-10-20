package twitter;

import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import java.time.Instant;

/**
 * Tests for the SocialNetwork class.
 * Verifies guessFollowsGraph() and influencers() implementations.
 */
public class SocialNetworkTest {

    private final Instant time1 = Instant.now();

    /* ---------------- Tests for guessFollowsGraph() ---------------- */

    // 1. Empty list of tweets
    @Test
    public void testEmptyListOfTweets() {
        List<Tweet> tweets = new ArrayList<>();
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("Graph should be empty for empty tweet list", graph.isEmpty());
    }

    // 2. Tweets without mentions
    @Test
    public void testTweetsWithoutMentions() {
        List<Tweet> tweets = Arrays.asList(
            new Tweet(1, "Alice", "Hello world!", time1)
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("Graph should be empty when tweets have no mentions", graph.isEmpty());
    }

    // 3. Single mention
    @Test
    public void testSingleMention() {
        List<Tweet> tweets = Arrays.asList(
            new Tweet(1, "Alice", "Hi @Bob!", time1)
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue("Graph should contain Alice", graph.containsKey("alice"));
        assertTrue("Alice should follow Bob", graph.get("alice").contains("bob"));
    }

    // 4. Multiple mentions
    @Test
    public void testMultipleMentions() {
        List<Tweet> tweets = Arrays.asList(
            new Tweet(1, "Alice", "Hi @Bob and @Charlie!", time1)
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        Set<String> expected = new HashSet<>(Arrays.asList("bob", "charlie"));
        assertEquals("Alice should follow both Bob and Charlie", expected, graph.get("alice"));
    }

    // 5. Multiple tweets from one user
    @Test
    public void testMultipleTweetsFromOneUser() {
        List<Tweet> tweets = Arrays.asList(
            new Tweet(1, "Alice", "Hi @Bob", time1),
            new Tweet(2, "Alice", "Hey @Charlie", time1)
        );
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        Set<String> expected = new HashSet<>(Arrays.asList("bob", "charlie"));
        assertEquals("Alice should follow both Bob and Charlie", expected, graph.get("alice"));
    }

    /* ---------------- Tests for influencers() ---------------- */

    // 6. Empty graph for influencers()
    @Test
    public void testEmptyGraphInfluencers() {
        Map<String, Set<String>> graph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(graph);
        assertTrue("Influencer list should be empty", influencers.isEmpty());
    }

    // 7. Single user without followers
    @Test
    public void testSingleUserWithoutFollowers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>());
        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals("Should contain only one user", 1, influencers.size());
        assertEquals("alice", influencers.get(0));
    }

    // 8. Single influencer
    @Test
    public void testSingleInfluencer() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Arrays.asList("bob")));
        graph.put("charlie", new HashSet<>(Arrays.asList("bob")));
        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals("Bob should be the top influencer", "bob", influencers.get(0));
    }

    // 9. Multiple influencers
    @Test
    public void testMultipleInfluencers() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        graph.put("dave", new HashSet<>(Arrays.asList("bob")));
        List<String> influencers = SocialNetwork.influencers(graph);
        assertEquals("Bob should be most followed", "bob", influencers.get(0));
        assertEquals("Charlie should be second", "charlie", influencers.get(1));
    }

    // 10. Tied influence
    @Test
    public void testTiedInfluence() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", new HashSet<>(Arrays.asList("bob")));
        graph.put("charlie", new HashSet<>(Arrays.asList("dave")));
        List<String> influencers = SocialNetwork.influencers(graph);
        assertTrue("Both Bob and Dave should appear", influencers.containsAll(Arrays.asList("bob", "dave")));
    }
}
