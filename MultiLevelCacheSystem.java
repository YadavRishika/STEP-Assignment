import java.util.*;

class VideoData {
    String videoId;
    String content;

    VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

public class MultiLevelCacheSystem {

    private LinkedHashMap<String, VideoData> L1;
    private HashMap<String, VideoData> L2;
    private HashMap<String, VideoData> L3;

    private HashMap<String, Integer> accessCount;

    private int l1Hits;
    private int l2Hits;
    private int l3Hits;

    private int L1_CAPACITY = 10000;
    private int L2_CAPACITY = 100000;

    public MultiLevelCacheSystem() {

        L1 = new LinkedHashMap<String, VideoData>(L1_CAPACITY, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                return size() > L1_CAPACITY;
            }
        };

        L2 = new HashMap<>();
        L3 = new HashMap<>();
        accessCount = new HashMap<>();
    }

    public void addVideoToDatabase(String videoId, String content) {
        L3.put(videoId, new VideoData(videoId, content));
    }

    public VideoData getVideo(String videoId) {

        if (L1.containsKey(videoId)) {
            l1Hits++;
            return L1.get(videoId);
        }

        if (L2.containsKey(videoId)) {
            l2Hits++;

            VideoData data = L2.get(videoId);

            L1.put(videoId, data);

            return data;
        }

        if (L3.containsKey(videoId)) {

            l3Hits++;

            VideoData data = L3.get(videoId);

            if (L2.size() < L2_CAPACITY) {
                L2.put(videoId, data);
            }

            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);

            return data;
        }

        return null;
    }

    public void invalidateVideo(String videoId) {
        L1.remove(videoId);
        L2.remove(videoId);
        L3.remove(videoId);
    }

    public void getStatistics() {

        int total = l1Hits + l2Hits + l3Hits;

        double l1Rate = total == 0 ? 0 : (l1Hits * 100.0) / total;
        double l2Rate = total == 0 ? 0 : (l2Hits * 100.0) / total;
        double l3Rate = total == 0 ? 0 : (l3Hits * 100.0) / total;

        System.out.println("L1 Hit Rate: " + l1Rate + "%");
        System.out.println("L2 Hit Rate: " + l2Rate + "%");
        System.out.println("L3 Hit Rate: " + l3Rate + "%");
    }

    public static void main(String[] args) {

        MultiLevelCacheSystem cache = new MultiLevelCacheSystem();

        cache.addVideoToDatabase("video_123", "Movie Data");
        cache.addVideoToDatabase("video_999", "Another Movie");

        System.out.println(cache.getVideo("video_123").content);
        System.out.println(cache.getVideo("video_123").content);

        System.out.println(cache.getVideo("video_999").content);

        cache.getStatistics();
    }
}