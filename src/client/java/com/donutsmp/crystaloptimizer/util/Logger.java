package com.donutsmp.crystaloptimizer.util;

import com.mojang.logging.LogUtils;

public class Logger {
    private static final String PREFIX = "[DonutSMP Crystal Optimizer] ";
    private final org.slf4j.Logger logger = LogUtils.getLogger();

    public void info(String message) { this.logger.info("{}{}", PREFIX, message); }
    public void warn(String message) { this.logger.warn("{}{}", PREFIX, message); }
    public void error(String message) { this.logger.error("{}{}", PREFIX, message); }
    public void debug(String message) { this.logger.debug("{}{}", PREFIX, message); }
}
