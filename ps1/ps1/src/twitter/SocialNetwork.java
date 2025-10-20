package twitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SocialNetwork provides methods that operate on a social network.
 *
 * A social network is represented by a Map<String, Set<String>> where map[A] is
 * the set of people that person A follows on Twitter, and all people are
 * represented by their Twitter usernames. Users can't follow themselves. If A
 * doesn't follow anybody, then map[A] may be the empty set, or A may not even exist
 * as a key in the map; this is true even if A is followed by other people in the network.
 * Twitter usernames are not case sensitive, so "ernie" is the same as "ERNie".
 */
public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     *
     * @param tweets a list of tweets providing the evidence, not modified by this method.
     * @return a social network (as defined above) in which Ernie follows Bert
     *         if and only if there is evidence for it in the given list of tweets.
     *         One kind of evidence that Ernie follows Bert is if Ernie
     *         @-mentions Bert in a tweet. This must be implemented.
     *         All the Twitter usernames in the returned social network must be
     *         either authors or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> graph = new HashMap<>();

        if (tweets == null) {
            return graph;
        }

        for (Tweet t : tweets) {
            if (t == null) continue;

            String author = normalize(t.getAuthor());
            if (author.isEmpty()) continue;

            Set<String> mentions = extractMentions(t.getText());

            // remove possible self-mention
            mentions.remove(author);

            if (!mentions.isEmpty()) {
                graph.computeIfAbsent(author, k -> new HashSet<>()).addAll(mentions);
            }
        }

        return graph;
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     *
     * @param followsGraph a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        Map<String, Integer> followerCount = new HashMap<>();

        if (followsGraph == null) return new ArrayList<>();

        // Ensure all authors appear in followerCount (even if they follow nobody)
        for (String author : followsGraph.keySet()) {
            String a = normalize(author);
            followerCount.putIfAbsent(a, 0);
        }

        // Count followers: for each author -> set of follows, increment count for followed users
        for (Map.Entry<String, Set<String>> e : followsGraph.entrySet()) {
            Set<String> follows = e.getValue();
            if (follows == null) continue;
            for (String followed : follows) {
                String f = normalize(followed);
                if (f.isEmpty()) continue;
                followerCount.put(f, followerCount.getOrDefault(f, 0) + 1);
            }
        }

        // Make sure users that appear only as mentioned (but not as keys) are also present
        Set<String> allUsers = new HashSet<>(followerCount.keySet());
        for (Set<String> follows : followsGraph.values()) {
            if (follows == null) continue;
            for (String u : follows) {
                allUsers.add(normalize(u));
            }
        }

        // Convert to list and sort by descending follower count, tie-break lexicographically
        List<String> users = new ArrayList<>(allUsers);
        users.sort((u1, u2) -> {
            int c1 = followerCount.getOrDefault(u1, 0);
            int c2 = followerCount.getOrDefault(u2, 0);
            if (c2 != c1) return Integer.compare(c2, c1); // descending
            return u1.compareTo(u2); // deterministic tie-break
        });

        return users;
    }

    /* ------------------- Helper methods ------------------- */

    // Normalize a username (handle nulls, trim, lower-case)
    private static String normalize(String username) {
        if (username == null) return "";
        return username.trim().toLowerCase();
    }

    // Extract @mentions from text using regex.
    // The regex tries to match @username where username contains letters, digits, or underscores.
    // It avoids matching email addresses by requiring a word boundary or start before '@'
    private static Set<String> extractMentions(String text) {
        Set<String> mentions = new HashSet<>();
        if (text == null || text.isEmpty()) return mentions;

        // regex: (?<!\w)@([A-Za-z0-9_]+)
        // - (?<!\w) ensures the '@' is not part of a word (avoids "email@domain")
        Pattern p = Pattern.compile("(?<!\\w)@([A-Za-z0-9_]+)");
        Matcher m = p.matcher(text);
        while (m.find()) {
            String raw = m.group(1);
            String normalized = normalize(raw);
            if (!normalized.isEmpty()) mentions.add(normalized);
        }
        return mentions;
    }
}
