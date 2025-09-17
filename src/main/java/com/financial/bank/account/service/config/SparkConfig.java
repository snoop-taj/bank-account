package com.financial.bank.account.service.config;

import lombok.AllArgsConstructor;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.SparkSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

@Configuration
@AllArgsConstructor
public class SparkConfig {

  private final AppProperties prop;

  @Bean
  public SparkSession sparkSession() throws ClassNotFoundException {
    var config = new SparkConf();

//    config.set("spark.master", "spark://localhost:7077");
//    config.set("spark.driver.port", "20002");
    config.set("spark.driver.host", "192.168.64.1");
//    config.set("spark.driver.host", "springboot");
//    config.set("spark.sql.warehouse.dir", "var/abdul");
//    config.set("spark.driver.bindAddress", "0.0.0.0");
//    config.set("spark.blockManager.port", "60601");
//    config.set("spark.shuffle.memoryFraction", "0");
//    config.set("spark.sql.shuffle.partitions", "200");
//    config.set("spark.executor.memoryOverhead", "2G");
//    config.set("spark.memory.storageFraction", "0.3");
//    config.set("spark.yarn.scheduler.heartbeat.interval-ms", "7200000");
//    config.set("spark.executor.heartbeatInterval", "12000000");
//    config.set("spark.network.timeout", "1200000");
//    config.set("spark.submit.deployMode", "cluster");
//    config.set("spark.local.ip", "127.0.0.1");
//    config.set("spark.shuffle.service.enabled", "false");
//    config.set("spark.broadcast.blockSize", "512m");
//    config.set("spark.dynamicAllocation.enabled", "false");
//    config.set("fs.defaultFS", "hdfs://namenode:9000");
//    config.set("spark.blockManager.port", "10025");
//    config.set("spark.driver.blockManager.port", "60601");
//    config.set("spark.driver.port", "10027"); //make all communication ports static (not necessary if you disabled firewalls, or if your nodes located in local network, otherwise you must open this ports in firewall settings)
//    config.set("spark.cores.max", "12");
//    config.set("spark.executor.memory", "6g");
//    config.set("spark.driver.host", "192.168.1.223"); //(necessary)
//    config.set("spark.serializer", "org.apache.spark.serializer.KryoSerializer");
//    config.set("spark.kryo.registrationRequired", "true");
//    config.registerKryoClasses(new Class[] {
//        Class.forName("scala.collection.mutable.WrappedArray.ofRef[_]"),
//        Class.forName("org.apache.spark.sql.types.StructType"),
//        Class.forName("org.apache.spark.sql.types.StructType"),
//        Class.forName("org.apache.spark.sql.types.StructField"),
//        Class.forName("org.apache.spark.sql.types.StructField"),
//        Class.forName("org.apache.spark.sql.types.StringType$"),
//        Class.forName("org.apache.spark.sql.types.LongType$"),
//        Class.forName("org.apache.spark.sql.types.BooleanType$"),
//        Class.forName("org.apache.spark.sql.types.DoubleType$"),
//        Class.forName("[[B"),
//        Class.forName("org.apache.spark.sql.types.Metadata"),
//        Class.forName("org.apache.spark.sql.types.ArrayType"),
//        Class.forName("org.apache.spark.sql.execution.joins.UnsafeHashedRelation"),
//        Class.forName("org.apache.spark.sql.catalyst.InternalRow"),
//        Class.forName("org.apache.spark.sql.catalyst.InternalRow"),
//        Class.forName("org.apache.spark.sql.catalyst.expressions.UnsafeRow"),
//        Class.forName("org.apache.spark.sql.catalyst.expressions.BoundReference"),
//        Class.forName("org.apache.spark.sql.execution.joins.LongHashedRelation"),
//        Class.forName("org.apache.spark.sql.execution.joins.LongToUnsafeRowMap"),
//        Class.forName("org.apache.spark.util.collection.BitSet"),
//        Class.forName("org.apache.spark.sql.types.DataType"),
//        Class.forName("org.apache.spark.sql.types.DataType"),
//        Class.forName("org.apache.spark.sql.types.NullType$"),
//        Class.forName("org.apache.spark.sql.types.IntegerType$"),
//        Class.forName("org.apache.spark.sql.types.TimestampType$"),
//        Class.forName("org.apache.spark.sql.execution.datasources.FileFormatWriter$"),
//        Class.forName("org.apache.spark.internal.io.FileCommitProtocol$TaskCommitMessage"),
//        Class.forName("scala.collection.immutable.Set$EmptySet$"),
//        Class.forName("scala.reflect.ClassTag$"),
//        Class.forName("java.lang.Class")
//    });
//    config.setJars(new String[] {"/code/target/data-ingestion-0.0.1-SNAPSHOT.jar"});
    config.setMaster(prop.getMasterUri());
    config.setAppName(prop.getAppName());
//    config.set("spark.scheduler.allocation.file", "hdfs://namenode:9000/data/spark/clients.json");
//    config.set("spark.dynamicAllocation.enabled", "true");
//    config.set("spark.dynamicAllocation.shuffleTracking.enabled", "true");
//    config.set("spark.decommission.enabled", "true");
//    config.set("spark.storage.decommission.shuffleBlocks.enabled", "true");
//    config.set("spark.dynamicAllocation.enabled", "true");
//    config.set("spark.executor.cores", "4");
//    config.set("spark.dynamicAllocation.minExecutors","1");
//    config.set("spark.dynamicAllocation.maxExecutors","10");
//    config.set("spark.executor.instances", "10");
//    config.set("spark.driver.extraClassPath", "./target/data-ingestion-0.0.1-SNAPSHOT.jar");
//    config.set("spark.executor.extraClassPath", "./target/data-ingestion-0.0.1-SNAPSHOT.jar");
//    config.set("spark.default.parallelism", "8");
//    config.set("spark.storage.replication.proactive", "true");
    var sparkCtx = new JavaSparkContext(config);
//    sparkCtx.addJar("./target/data-ingestion-0.0.1-SNAPSHOT.jar");
//    sparkCtx.addFile(prop.getFilePath());
    return SparkSession
        .builder()
//        .appName(prop.getAppName())
//        .master(prop.getMasterUri())
        .config(config)
        .sparkContext(sparkCtx.sc())
        .getOrCreate();
  }

  @Bean
  public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
    return new PropertySourcesPlaceholderConfigurer();
  }

}
