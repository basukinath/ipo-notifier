package com.ipodigest.notifier;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectPackages({
    "com.ipodigest.notifier.notification",
    "com.ipodigest.notifier.service",
    "com.ipodigest.notifier.controller",
    "com.ipodigest.notifier.repository",
    "com.ipodigest.notifier.model",
    "com.ipodigest.notifier.scheduler",
    "com.ipodigest.notifier.integration"
})
public class TestSuite {
}