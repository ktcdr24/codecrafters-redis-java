package redis;

public class RedisInstanceProperties {

    private RedisInstanceType instanceType = null;
    private String primaryReplId = null;
    private Long primaryReplicationOffset = null;

    private String primaryRedisInstanceHost = null;
    private Integer primaryRedisInstancePort = null;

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
        props.instanceType = RedisInstanceType.REPLICA;
        String[] parts = primaryRedisInstance.split(" ");
        props.primaryRedisInstanceHost = parts[0];
        props.primaryRedisInstancePort = Integer.parseInt(parts[1]);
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

    public String primaryRedisInstanceHost() {
        return this.primaryRedisInstanceHost;
    }

    public Integer primaryRedisInstancePort() {
        return this.primaryRedisInstancePort;
    }

}
