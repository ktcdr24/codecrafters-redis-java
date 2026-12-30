package redis;

public class RedisInstanceProperties {

    private RedisInstanceType instanceType = null;
    private String primaryReplId = null;
    private Long primaryReplicationOffset = null;

    private String primaryRedisInstance = null;

    private RedisInstanceProperties() {
    }

    public static RedisInstanceProperties initializePrimary() {
        var props = new RedisInstanceProperties();
        props.instanceType = RedisInstanceType.PRIMARY;
        props.primaryReplId = "8371b4fb1155b71f4a04d3e1bc3e18c4a990aeeb";
        props.primaryReplicationOffset = 0L;
        return props;
    }

    public static RedisInstanceProperties initializeReplica(String primaryRedisInstance) {
        var props = new RedisInstanceProperties();
        props.primaryRedisInstance = primaryRedisInstance;
        return props;
    }

    public RedisInstanceType instanceType() {
        return this.instanceType;
    }

    public String primaryReplId() {
        return this.primaryReplId;
    }

    public Long primaryReplicationOffset() {
        return this.primaryReplicationOffset;
    }

    public String primaryRedisInstance() {
        return this.primaryRedisInstance;
    }

}
