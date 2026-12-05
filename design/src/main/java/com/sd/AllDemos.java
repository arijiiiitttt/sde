package com.sd;

import java.lang.reflect.Method;

/**
 * Runs EVERY self-checking demo in this repository and prints a summary.
 *   ./run.sh                      (all demos)
 *   ./run.sh com.sd.hld.algo.LsmTree   (one demo)
 * Each demo asserts its own behaviour (see com.sd.common.T) and throws if something is wrong.
 */
public class AllDemos {
    static final String[] DEMOS = {
        "com.sd.hld.algo.Base62Codec",
        "com.sd.hld.algo.BloomFilter",
        "com.sd.hld.algo.ConsistentHashing",
        "com.sd.hld.algo.CountMinSketch",
        "com.sd.hld.algo.Geohash",
        "com.sd.hld.algo.HyperLogLog",
        "com.sd.hld.algo.InvertedIndex",
        "com.sd.hld.algo.LsmTree",
        "com.sd.hld.algo.MerkleTree",
        "com.sd.hld.algo.QuadTree",
        "com.sd.hld.algo.RendezvousHashing",
        "com.sd.hld.algo.SkipList",
        "com.sd.hld.algo.SnowflakeId",
        "com.sd.hld.algo.StreamingAlgorithms",
        "com.sd.hld.algo.TrieAutocomplete",
        "com.sd.hld.cache.CachePatterns",
        "com.sd.hld.cases.AdClickAggregator",
        "com.sd.hld.cases.BlobStoreS3Lite",
        "com.sd.hld.cases.ChatServer",
        "com.sd.hld.cases.DistributedCacheCluster",
        "com.sd.hld.cases.FileSyncDropbox",
        "com.sd.hld.cases.Leaderboard",
        "com.sd.hld.cases.MetricsMonitoring",
        "com.sd.hld.cases.MiniRedis",
        "com.sd.hld.cases.NewsFeedFanout",
        "com.sd.hld.cases.ProximityService",
        "com.sd.hld.cases.UrlShortenerService",
        "com.sd.hld.cases.WalletLedger",
        "com.sd.hld.cases.WebCrawler",
        "com.sd.hld.distributed.Crdts",
        "com.sd.hld.distributed.DistributedTransactions",
        "com.sd.hld.distributed.FailureDetectionAndElection",
        "com.sd.hld.distributed.FencingLock",
        "com.sd.hld.distributed.GossipSimulation",
        "com.sd.hld.distributed.LeaderFollowerReplication",
        "com.sd.hld.distributed.LogicalClocks",
        "com.sd.hld.distributed.PaxosSingleDecree",
        "com.sd.hld.distributed.QuorumKvStore",
        "com.sd.hld.distributed.RaftConsensus",
        "com.sd.hld.distributed.ShardingStrategies",
        "com.sd.hld.lb.LoadBalancers",
        "com.sd.hld.messaging.MiniKafka",
        "com.sd.hld.messaging.OutboxPattern",
        "com.sd.hld.messaging.VisibilityTimeoutQueue",
        "com.sd.hld.microservices.ApiGateway",
        "com.sd.hld.microservices.EventSourcingCqrs",
        "com.sd.hld.microservices.ServiceRegistry",
        "com.sd.hld.ratelimit.RateLimiters",
        "com.sd.hld.resilience.BulkheadAndTimeout",
        "com.sd.hld.resilience.CircuitBreaker",
        "com.sd.hld.resilience.IdempotencyKeys",
        "com.sd.hld.resilience.RetryPolicy",
        "com.sd.lld.basics.Immutability",
        "com.sd.lld.basics.OopPillars",
        "com.sd.lld.basics.Solid",
        "com.sd.lld.cases.AtmMachine",
        "com.sd.lld.cases.Blackjack",
        "com.sd.lld.cases.BookMyShow",
        "com.sd.lld.cases.ChessGame",
        "com.sd.lld.cases.CustomHashMap",
        "com.sd.lld.cases.DagScheduler",
        "com.sd.lld.cases.ElevatorSystem",
        "com.sd.lld.cases.FoodDelivery",
        "com.sd.lld.cases.HotelBooking",
        "com.sd.lld.cases.InMemoryFileSystem",
        "com.sd.lld.cases.KvStoreWithTtl",
        "com.sd.lld.cases.LfuCache",
        "com.sd.lld.cases.LibraryManagement",
        "com.sd.lld.cases.LoggerFramework",
        "com.sd.lld.cases.LruCache",
        "com.sd.lld.cases.MeetingRoomScheduler",
        "com.sd.lld.cases.NotificationService",
        "com.sd.lld.cases.OrderBook",
        "com.sd.lld.cases.ParkingLot",
        "com.sd.lld.cases.PubSubSystem",
        "com.sd.lld.cases.RideSharing",
        "com.sd.lld.cases.ShoppingCart",
        "com.sd.lld.cases.SnakeAndLadder",
        "com.sd.lld.cases.SocialFeedLite",
        "com.sd.lld.cases.Splitwise",
        "com.sd.lld.cases.SpreadsheetEngine",
        "com.sd.lld.cases.TicTacToe",
        "com.sd.lld.cases.TrafficSignal",
        "com.sd.lld.cases.VendingMachine",
        "com.sd.lld.concurrency.AtomicsAndMemoryModel",
        "com.sd.lld.concurrency.BoundedBlockingQueue",
        "com.sd.lld.concurrency.CompletableFuturePipeline",
        "com.sd.lld.concurrency.CustomThreadPool",
        "com.sd.lld.concurrency.DeadlockAvoidance",
        "com.sd.lld.concurrency.DelayedScheduler",
        "com.sd.lld.concurrency.DiningPhilosophers",
        "com.sd.lld.concurrency.ReadWriteCache",
        "com.sd.lld.concurrency.SynchronizersDemo",
        "com.sd.lld.concurrency.VirtualThreadsDemo",
        "com.sd.lld.patterns.behavioral.ChainOfResponsibilityPattern",
        "com.sd.lld.patterns.behavioral.CommandPattern",
        "com.sd.lld.patterns.behavioral.DependencyInjectionAndRepository",
        "com.sd.lld.patterns.behavioral.InterpreterPattern",
        "com.sd.lld.patterns.behavioral.IteratorPattern",
        "com.sd.lld.patterns.behavioral.MediatorPattern",
        "com.sd.lld.patterns.behavioral.MementoPattern",
        "com.sd.lld.patterns.behavioral.NullObjectPattern",
        "com.sd.lld.patterns.behavioral.ObserverPattern",
        "com.sd.lld.patterns.behavioral.SpecificationPattern",
        "com.sd.lld.patterns.behavioral.StatePattern",
        "com.sd.lld.patterns.behavioral.StrategyPattern",
        "com.sd.lld.patterns.behavioral.TemplateMethodPattern",
        "com.sd.lld.patterns.behavioral.VisitorPattern",
        "com.sd.lld.patterns.creational.AbstractFactoryPattern",
        "com.sd.lld.patterns.creational.BuilderPattern",
        "com.sd.lld.patterns.creational.FactoryMethodPattern",
        "com.sd.lld.patterns.creational.ObjectPoolPattern",
        "com.sd.lld.patterns.creational.PrototypePattern",
        "com.sd.lld.patterns.creational.SingletonPattern",
        "com.sd.lld.patterns.structural.AdapterPattern",
        "com.sd.lld.patterns.structural.BridgePattern",
        "com.sd.lld.patterns.structural.CompositePattern",
        "com.sd.lld.patterns.structural.DecoratorPattern",
        "com.sd.lld.patterns.structural.FacadePattern",
        "com.sd.lld.patterns.structural.FlyweightPattern",
        "com.sd.lld.patterns.structural.ProxyPattern"
    };

    public static void main(String[] args) throws Exception {
        int ok = 0; java.util.List<String> failed = new java.util.ArrayList<>(); String lastGroup = "";
        for (String name : DEMOS) {
            String group = name.substring(0, name.lastIndexOf('.'));
            if (!group.equals(lastGroup)) { System.out.println("\n[" + group.replace("com.sd.", "") + "]"); lastGroup = group; }
            long t0 = System.nanoTime();
            try {
                Method m = Class.forName(name).getMethod("main", String[].class); m.invoke(null, (Object) new String[0]);
                System.out.printf("  PASS  %-40s %4d ms%n", name.substring(name.lastIndexOf('.') + 1), (System.nanoTime() - t0) / 1_000_000); ok++;
            } catch (Throwable t) {
                Throwable c = t.getCause() != null ? t.getCause() : t; System.out.println("  FAIL  " + name + " -> " + c); failed.add(name);
            }
        }
        System.out.println("\n==== " + ok + "/" + DEMOS.length + " demos passed ====");
        if (!failed.isEmpty()) { System.out.println("FAILED: " + failed); System.exit(1); }
        System.exit(0);
    }
}
