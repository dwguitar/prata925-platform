package com.prata925.domain.port.out;

import java.time.LocalDate;

public interface OpsRepositoryPort {
    int countOrdersOn(LocalDate date);

    int countOrdersInMonth(int year, int month);

    long sumGmvInMonth(int year, int month);

    long averageTicketInMonth(int year, int month);
}
