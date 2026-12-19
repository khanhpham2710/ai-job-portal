-- Atomic token-bucket rate limiter.
-- KEYS[1]  bucket key          ARGV[1]  capacity (max tokens)
-- ARGV[2]  refill rate /sec    ARGV[3]  now (ms)      ARGV[4]  tokens requested
local key       = KEYS[1]
local capacity  = tonumber(ARGV[1])
local rate      = tonumber(ARGV[2])
local now       = tonumber(ARGV[3])
local requested = tonumber(ARGV[4])

local bucket = redis.call('HMGET', key, 'tokens', 'ts')
local tokens = tonumber(bucket[1])
local ts     = tonumber(bucket[2])

-- first time we see this client: start with a full bucket
if tokens == nil then
  tokens = capacity
  ts     = now
end

-- refill based on how much time has passed
local delta = math.max(0, now - ts) / 1000.0
tokens = math.min(capacity, tokens + delta * rate)

local allowed = 0
if tokens >= requested then
  tokens  = tokens - requested
  allowed = 1
end

redis.call('HMSET', key, 'tokens', tokens, 'ts', now)
-- let an idle bucket expire once it would be full again
redis.call('EXPIRE', key, math.ceil(capacity / rate) + 1)

local retry = 0
if allowed == 0 then
  retry = math.ceil((requested - tokens) / rate)
end

-- returns: { allowed(1/0), tokens remaining, retry-after seconds }
return { allowed, math.floor(tokens), retry }