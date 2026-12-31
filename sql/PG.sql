/*
 Navicat Premium Dump SQL

 Source Server         : PostgreSQL
 Source Server Type    : PostgreSQL
 Source Server Version : 180007 (180007)
 Source Host           : localhost:5432
 Source Catalog        : fjycxt
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 180007 (180007)
 File Encoding         : 65001

 Date: 31/12/2026 22:00:38
*/


-- ----------------------------
-- Sequence structure for base_region_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."base_region_id_seq";
CREATE SEQUENCE "public"."base_region_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for housing_price_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "public"."housing_price_id_seq";
CREATE SEQUENCE "public"."housing_price_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Table structure for base_region
-- ----------------------------
DROP TABLE IF EXISTS "public"."base_region";
CREATE TABLE "public"."base_region" (
  "id" int8 NOT NULL DEFAULT nextval('base_region_id_seq'::regclass),
  "province" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "city" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "county" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "town" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "url" varchar(256) COLLATE "pg_catalog"."default" NOT NULL,
  "deleted" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."base_region"."id" IS '主键';
COMMENT ON COLUMN "public"."base_region"."province" IS '省';
COMMENT ON COLUMN "public"."base_region"."city" IS '市';
COMMENT ON COLUMN "public"."base_region"."county" IS '县区';
COMMENT ON COLUMN "public"."base_region"."town" IS '区域';
COMMENT ON COLUMN "public"."base_region"."url" IS 'URL';
COMMENT ON COLUMN "public"."base_region"."deleted" IS '逻辑删除：0未删除，1已删除';

-- ----------------------------
-- Table structure for housing_price
-- ----------------------------
DROP TABLE IF EXISTS "public"."housing_price";
CREATE TABLE "public"."housing_price" (
  "id" int8 NOT NULL DEFAULT nextval('housing_price_id_seq'::regclass),
  "region_id" int8 NOT NULL,
  "year" int4 NOT NULL,
  "month" int4 NOT NULL,
  "price" int4 NOT NULL,
  "change_rate" float8 NOT NULL,
  "deleted" int8 NOT NULL DEFAULT 0
)
;
COMMENT ON COLUMN "public"."housing_price"."id" IS '主键';
COMMENT ON COLUMN "public"."housing_price"."region_id" IS '区域id';
COMMENT ON COLUMN "public"."housing_price"."year" IS '年份';
COMMENT ON COLUMN "public"."housing_price"."month" IS '月份';
COMMENT ON COLUMN "public"."housing_price"."price" IS '房价';
COMMENT ON COLUMN "public"."housing_price"."change_rate" IS '环比';
COMMENT ON COLUMN "public"."housing_price"."deleted" IS '逻辑删除标识，0未删除，1已删除';

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."base_region_id_seq"
OWNED BY "public"."base_region"."id";
SELECT setval('"public"."base_region_id_seq"', 1, false);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "public"."housing_price_id_seq"
OWNED BY "public"."housing_price"."id";
SELECT setval('"public"."housing_price_id_seq"', 1, false);

-- ----------------------------
-- Indexes structure for table base_region
-- ----------------------------
CREATE INDEX "idx_base_region_region" ON "public"."base_region" USING btree (
  "province" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "city" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "county" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "town" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table base_region
-- ----------------------------
ALTER TABLE "public"."base_region" ADD CONSTRAINT "base_region_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table housing_price
-- ----------------------------
CREATE INDEX "idx_housing_price_month" ON "public"."housing_price" USING btree (
  "month" "pg_catalog"."int4_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_housing_price_region_id" ON "public"."housing_price" USING btree (
  "region_id" "pg_catalog"."int8_ops" ASC NULLS LAST
);
CREATE INDEX "idx_housing_price_year" ON "public"."housing_price" USING btree (
  "year" "pg_catalog"."int4_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Primary Key structure for table housing_price
-- ----------------------------
ALTER TABLE "public"."housing_price" ADD CONSTRAINT "housing_price_pkey" PRIMARY KEY ("id");
