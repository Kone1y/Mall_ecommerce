-- seckill_deduct.lua
-- 秒杀库存原子扣减
-- KEYS[1] = seckill:stock:{productId}  库存 key
-- KEYS[2] = seckill:limit:{productId}  已售 key
-- ARGV[1] = userId
-- ARGV[2] = quantity

local stockKey = KEYS[1]
local limitKey = KEYS[2]
local quantity = tonumber(ARGV[2])

local stock = tonumber(redis.call('GET', stockKey))
if stock == nil or stock < quantity then
    return 0
end

redis.call('DECRBY', stockKey, quantity)
redis.call('INCRBY', limitKey, 1)
return 1
