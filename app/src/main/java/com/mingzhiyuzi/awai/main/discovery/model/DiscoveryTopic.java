package com.mingzhiyuzi.awai.main.discovery.model;

public class DiscoveryTopic {
    private final long id;
    private final String title;
    private final String description;
    private final int postCount;

    public DiscoveryTopic(
            long id,
            String title,
            String description,
            int postCount
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.postCount = postCount;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPostCount() {
        return postCount;
    }
}
