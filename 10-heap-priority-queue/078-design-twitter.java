/*
 * Twitter System Design - Machine Coding
 * Design postTweet, follow, unfollow and getNewsFeed (the 10 newest tweet ids posted by the user
 * and by the people they follow, newest first).
 * Example: postTweet(1,5), getNewsFeed(1) -> [5], follow(1,2), postTweet(2,6),
 *          getNewsFeed(1) -> [6,5], unfollow(1,2), getNewsFeed(1) -> [5]
 * F = number of followees of the user asking for the feed.
 */
class Twitter {
    /*
     * BETTER - newest 10 tweets per person, merged with a max heap
     * Intuition: the feed has only 10 tweets, so no one can contribute more than their own 10
     *   newest. Selecting only 10 from self and from each followee makes the execution faster.
     * Variables:
     *   userMap    = map (userId -> User). We need to store all the users globally, and a map
     *                gives faster look-up.
     *   globalTime = counter used as the time of each tweet, maintained globally.
     *   User       = `userId`, list of `tweets` (newest first) and set of `followees` (the people
     *                user is following). Followers are not stored.
     * Approach:
     *   1. We need to store the list of tweets posted by any user. They must stay ordered on the
     *      timestamp (a hash set keeps no order), so we use `LinkedList` and insert at `head`
     *      everytime.
     *   2. constructor -> initialize the private members.
     *   3. postTweet() -> if the user doesn't exist yet, create one and post tweet with global
     *      timestamp.
     *   4. follow() -> if the `followee` or the `follower` doesn't exist, create them. Then, the
     *      `follower` follows the `followee`. Following yourself is ignored.
     *   5. unfollow() -> if the `followee` is not present in the `followees list` of the
     *      follower -> return as not possible to unfollow. Else, `follower` unfollows the
     *      `followee`.
     *   6. getNewsFeed() -> get self tweets (only 10) and tweets from followees (only 10 from
     *      each). Add all these to a Priority Queue, a max heap on time. Then, poll only the top
     *      10 and add.
     * Dry run: a tweet is written as (time, tweetId)
     *   call              globalTime  user 1: tweets, followees   user 2: tweets   result
     *   postTweet(1,5)    1           [(1,5)], {}                 -
     *   getNewsFeed(1)    1           pq {(1,5)}                                   [5]
     *   follow(1,2)       1           [(1,5)], {2}                []
     *   postTweet(2,6)    2           [(1,5)], {2}                [(2,6)]
     *   getNewsFeed(1)    2           pq {(2,6),(1,5)}                             [6,5]
     *   unfollow(1,2)     2           [(1,5)], {}                 [(2,6)]
     *   getNewsFeed(1)    2           pq {(1,5)}                                   [5]
     *
     *   The limit of 10: if user 2 has posted tweets 101 to 112 (in that order) and user 1
     *   follows only user 2 and has no tweets, the pq gets 112 down to 103 (ten tweets); 102
     *   and 101 are never added. Feed = [112,111,110,109,108,107,106,105,104,103].
     * TC: postTweet, follow, unfollow: O(1) on average (HashMap, HashSet, LinkedList.addFirst)
     *     getNewsFeed: O((F + 1) log(F + 1)). At most 10 * (F + 1) tweets go into the PQ and at
     *     most 10 are polled, and 10 is a constant. get(i) on a LinkedList is O(i), but i < 10.
     * SC: O(users + tweets + follow links) overall, O(F) extra for getNewsFeed
     */
    // Tweet object has time and tweetId
    private class Tweet {
        private int time;
        private int tweetId;

        Tweet(int time, int tweetId) {
            this.time = time;
            this.tweetId = tweetId;
        }
    }

    // User has userId, its tweets, and its followees, i.e, the users which the currentUser is following on Twitter. So, user is a follower and the `followees` are the users they are following.
    private class User {
        private int userId;
        private List<Tweet> tweets;
        private Set<Integer> followees;

        User(int userId) {
            this.userId = userId;
            this.tweets = new LinkedList<>();
            this.followees = new HashSet<>();
        }

        public void addTweet(Tweet tweet) {
            this.tweets.addFirst(tweet);
        }

        public void addFollowee(int id) {
            this.followees.add(id);
        }

        public void removeFollowee(int id) {
            this.followees.remove(id);
        }
    }

    private Map<Integer, User> userMap;
    private int globalTime;

    public Twitter() {
        userMap = new HashMap<>();
        globalTime = 0;
    }

    public void postTweet(int userId, int tweetId) {
        globalTime++;

        if (!userMap.containsKey(userId)) {
            userMap.put(userId, new User(userId));
        }
        User user = userMap.get(userId);
        Tweet tweet = new Tweet(globalTime, tweetId);

        user.addTweet(tweet);
    }

    public List<Integer> getNewsFeed(int userId) {
        if (!userMap.containsKey(userId)) {
            return new ArrayList<>();
        }

        // max heap
        PriorityQueue<Tweet> pq = new PriorityQueue<>((a, b) -> b.time - a.time);
        // top 10 tweets of user and its followees.
        User user = userMap.get(userId);

        // User user is already fetched and known to exist at this point
        // Add user's own tweets
        List<Tweet> selfTweets = user.tweets;
        for (int i = 0; i < selfTweets.size() && i < 10; i++) {
            pq.offer(selfTweets.get(i));
        }

        // Add tweets from followees
        for (int followeeId : user.followees) {
            User followee = userMap.get(followeeId);
            if (followee != null) {
                // ensure followees exist
                List<Tweet> followeeTweets = followee.tweets;
                for (int i = 0; i < followeeTweets.size() && i < 10; i++) {
                    pq.offer(followeeTweets.get(i));
                }
            }
        }

        // first 10 tweets
        int count = 0;
        List<Integer> res = new ArrayList<>();
        while (!pq.isEmpty() && count < 10) {
            Tweet tweet = pq.poll();
            res.add(tweet.tweetId);
            count++;
        }
        return res;
    }

    public void follow(int followerId, int followeeId) {
        if (followerId == followeeId) {
            return; // User cannot follow self
        }

        // Ensure the follower exists
        if (!userMap.containsKey(followerId)) {
            userMap.put(followerId, new User(followerId));
        }

        // Ensure the followee exists
        if (!userMap.containsKey(followeeId)) {
            userMap.put(followeeId, new User(followeeId));
        }

        userMap.get(followerId).addFollowee(followeeId);
    }

    public void unfollow(int followerId, int followeeId) {
        User user = userMap.get(followerId);
        if (user == null) {
            return;
        } 

        if(!user.followees.contains(followeeId)) {
            return; 
        }

        // userMap.get(followerId).removeFollowee(followeeId);
        user.removeFollowee(followeeId);
    }
}

/**
 * Your Twitter object will be instantiated and called as such:
 * Twitter obj = new Twitter();
 * obj.postTweet(userId,tweetId);
 * List<Integer> param_2 = obj.getNewsFeed(userId);
 * obj.follow(followerId,followeeId);
 * obj.unfollow(followerId,followeeId);
 */
