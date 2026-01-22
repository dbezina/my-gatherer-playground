package org.bezina.sec03;

import java.util.List;

record Employee(String title,
                List<Employee> directReports) {}
