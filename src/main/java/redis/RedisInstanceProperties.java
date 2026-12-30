package redis;

public class RedisInstanceProperties {

    private RedisInstanceType instanceType;

    private RedisInstanceProperties(RedisInstanceType instanceType) {
        this.instanceType = instanceType;
    }

    public RedisInstanceType instanceType() {
        return this.instanceType;
    }

    public static final class Builder {
        private RedisInstanceType instanceType = null; 

        public Builder instanceType(RedisInstanceType instanceType) {
            this.instanceType = instanceType;
            return this;
        }

        public RedisInstanceProperties build() {
            return new RedisInstanceProperties(instanceType);
        }
    }

}
