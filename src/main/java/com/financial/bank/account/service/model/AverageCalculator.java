package com.financial.bank.account.service.model;

import org.apache.spark.sql.Encoder;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.expressions.Aggregator;

public class AverageCalculator extends Aggregator<Client, Average, Double> {

  @Override
  public Average zero() {
    return new Average(0L, 0L);
  }

  @Override
  public Average reduce(Average b, Client a) {
    var newSum = b.getSum() + a.getSalary();
    var newCount = b.getCount() + 1;
    b.setSum(newSum);
    b.setCount(newCount);
    return b;
  }

  @Override
  public Average merge(Average b1, Average b2) {
    var mergedSum = b1.getSum() + b2.getSum();
    var mergedCount = b1.getCount() + b2.getCount();
    b1.setSum(mergedSum);
    b1.setCount(mergedCount);
    return b1;
  }

  @Override
  public Double finish(Average reduction) {
    return ((double) reduction.getSum()) / reduction.getCount();
  }

  @Override
  public Encoder<Average> bufferEncoder() {
    return Encoders.bean(Average.class);
  }

  @Override
  public Encoder<Double> outputEncoder() {
    return Encoders.DOUBLE();
  }
}
