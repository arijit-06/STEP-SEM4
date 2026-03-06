import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================
 * MAIN CLASS - RealTimeAnalyticsDashboard
 * ============================================================
 *
 * Use Case 1: Real-Time Website Analytics Dashboard
 *
 * Description:
 * This system simulates a real-time analytics engine used
 * by large websites to track live traffic statistics.
 *
 * Features:
 * - Processes page view events in real-time
 * - Tracks visit counts per page
 * - Tracks unique visitors per page
 * - Tracks traffic sources (Google, Facebook, Direct, etc.)
 * - Maintains Top 10 most visited pages
 * - Updates dashboard every 5 seconds
 *
 * Hash tables are used to guarantee O(1) updates for
 * high-throughput traffic streams.
 *
 * @author Oreoz
 */

public class RealTimeAnalyticsDashboard {

    public static void main(String[] args) throws InterruptedException {

        AnalyticsEngine engine = new AnalyticsEngine();

        System.out.println("=====================================");
        System.out.println(" Real-Time Analytics Dashboard v1.0 ");
        System.out.println("=====================================\n");

        engine.processEvent(new PageEvent("/article/breaking-news","user_123","google"));
        engine.processEvent(new PageEvent("/article/breaking-news","user_456","facebook"));
        engine.processEvent(new PageEvent("/sports/championship","user_111","google"));
        engine.processEvent(new PageEvent("/sports/championship","user_222","direct"));
        engine.processEvent(new PageEvent("/sports/championship","user_333","google"));

        for(int i=0;i<100;i++)
        {
            engine.processEvent(new PageEvent("/article/breaking-news","user_"+i,"google"));
        }

        for(int i=0;i<70;i++)
        {
            engine.processEvent(new PageEvent("/sports/championship","sport_"+i,"facebook"));
        }

        engine.startDashboard();
    }
}


/**
 * ============================================================
 * CLASS - PageEvent
 * ============================================================
 *
 * Represents an incoming page view event.
 */

class PageEvent {

    String url;
    String userId;
    String source;

    public PageEvent(String url,String userId,String source)
    {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}


/**
 * ============================================================
 * CLASS - AnalyticsEngine
 * ============================================================
 *
 * Handles real-time analytics processing.
 */

class AnalyticsEngine {

    private ConcurrentHashMap<String,Integer> pageVisits = new ConcurrentHashMap<>();

    private ConcurrentHashMap<String,Set<String>> uniqueVisitors = new ConcurrentHashMap<>();

    private ConcurrentHashMap<String,Integer> trafficSources = new ConcurrentHashMap<>();

    public void processEvent(PageEvent event)
    {

        pageVisits.put(
                event.url,
                pageVisits.getOrDefault(event.url,0) + 1
        );

        uniqueVisitors.putIfAbsent(event.url,new HashSet<>());
        uniqueVisitors.get(event.url).add(event.userId);

        trafficSources.put(
                event.source,
                trafficSources.getOrDefault(event.source,0) + 1
        );
    }

    private List<Map.Entry<String,Integer>> getTopPages()
    {

        PriorityQueue<Map.Entry<String,Integer>> pq =
                new PriorityQueue<>(
                        Map.Entry.comparingByValue()
                );

        for(Map.Entry<String,Integer> entry : pageVisits.entrySet())
        {
            pq.offer(entry);

            if(pq.size() > 10)
                pq.poll();
        }

        List<Map.Entry<String,Integer>> result = new ArrayList<>();

        while(!pq.isEmpty())
            result.add(pq.poll());

        Collections.reverse(result);

        return result;
    }

    public void displayDashboard()
    {

        System.out.println("\n================ DASHBOARD ================");

        System.out.println("\nTop Pages:");

        List<Map.Entry<String,Integer>> topPages = getTopPages();

        int rank = 1;

        for(Map.Entry<String,Integer> page : topPages)
        {

            int unique = uniqueVisitors.get(page.getKey()).size();

            System.out.println(
                    rank + ". " + page.getKey()
                            + " - " + page.getValue() + " views"
                            + " (" + unique + " unique)"
            );

            rank++;
        }

        System.out.println("\nTraffic Sources:");

        for(Map.Entry<String,Integer> src : trafficSources.entrySet())
        {
            System.out.println(src.getKey() + " → " + src.getValue());
        }

        System.out.println("===========================================");
    }


    public void startDashboard()
    {

        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(1);

        scheduler.scheduleAtFixedRate(
                this::displayDashboard,
                0,
                5,
                TimeUnit.SECONDS
        );
    }
}