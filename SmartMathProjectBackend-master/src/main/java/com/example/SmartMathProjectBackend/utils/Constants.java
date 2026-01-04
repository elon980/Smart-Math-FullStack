package com.example.SmartMathProjectBackend.utils;

public class Constants {

    public static final double SUCCESS_THRESHOLD = 0.8;
    public static final int MIN_QUESTIONS = 15;
    public static final int MAX_QUESTIONS = 20;
    public static final int STREAK = 5;
    public static final char[] ADD_SUB_OPERATORS = {'+', '-'};
    public static final char[] MULT_DEV_OPERATORS = {'*', '/'};
    public static final char[] EQ_OPERATORS = {'+', '-'};
    public static final int[] ADD_SUB_LIMIT = {10, 30, 50};
    public static final int[] MULT_DEV_LIMIT = {4, 6, 8};
    public static final int[] EQ_LIMIT = {10, 15, 20};
    public static final int SIX_HOURS = 6 * 60 * 60 * 1000;
    public static final double MIN_RESPONSE_TIME_SECONDS = 1.1;
    public static final double PERFECT_SCORE_THRESHOLD = 0.98;
    public static final int CONSECUTIVE_CORRECT_THRESHOLD = 15;
    public static final double TIME_VARIATION_THRESHOLD = 0.3;
    public static final double THIRD = 0.3;
    public static final String CLUSTERING_JOB_TIME = "0 0 2 * * ?";
    public static final int NUMBER_OF_CLUSTERS = 3;
    public static final int CLUSTERING_ITERATIONS = 10000;


}