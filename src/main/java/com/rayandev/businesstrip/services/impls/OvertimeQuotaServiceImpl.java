package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.overtimeDto.CreateOvertimeQuotaRequestDto;
import com.rayandev.businesstrip.dtos.overtimeDto.MonthlyOvertimeQuotaResponseDto;
import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeQuotaResponseDto;
import com.rayandev.businesstrip.entites.AnnualOvertimeQuota;
import com.rayandev.businesstrip.entites.MonthlyOvertimeQuota;
import com.rayandev.businesstrip.exceptions.ConflictException;
import com.rayandev.businesstrip.repositories.AnnualOvertimeQuotaRepository;
import com.rayandev.businesstrip.repositories.MonthlyOvertimeQuotaRepository;
import com.rayandev.businesstrip.repositories.OvertimeRepository;
import com.rayandev.businesstrip.services.OvertimeQuotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OvertimeQuotaServiceImpl implements OvertimeQuotaService {
    private final AnnualOvertimeQuotaRepository annualQuotaRepository;
    private final MonthlyOvertimeQuotaRepository monthlyQuotaRepository;
    private final OvertimeRepository overtimeRepository;

    @Override
    @Transactional
    public OvertimeQuotaResponseDto createQuota(CreateOvertimeQuotaRequestDto request) {
        int year = request.getYear();
        if (annualQuotaRepository.existsById(year)) {
            throw new ConflictException("Overtime quota already exists.");
        }

        long allocated = 0;
        for (int seats : request.getAllocations()) {
            allocated += seats;
        }
        if (allocated > request.getTotalSeats()) {
            throw new ConflictException("Monthly allocations exceed the annual quota.");
        }

        AnnualOvertimeQuota annual = new AnnualOvertimeQuota();
        annual.setQuotaYear(year);
        annual.setTotalSeats(request.getTotalSeats());
        AnnualOvertimeQuota savedAnnual = annualQuotaRepository.save(annual);

        List<MonthlyOvertimeQuota> months = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            MonthlyOvertimeQuota quota = new MonthlyOvertimeQuota();
            quota.setOvertimeMonth(LocalDate.of(year, month, 1));
            quota.setAnnualOvertimeQuota(savedAnnual);
            quota.setAllocatedSeats(request.getAllocations().get(month - 1));
            months.add(quota);
        }
        monthlyQuotaRepository.saveAll(months);
        log.info("Overtime quota created: year={}, totalSeats={}, allocatedSeats={}",
                year, request.getTotalSeats(), allocated);
        return getQuotaByYear(year);
    }

    @Override
    public OvertimeQuotaResponseDto getQuotaByYear(Integer year) {
        if (year == null || year < 1 || year > 9999) {
            throw new ConflictException("Year must be between 1 and 9999.");
        }
        var annual = annualQuotaRepository.findById(year);
        int totalSeats = annual.map(AnnualOvertimeQuota::getTotalSeats).orElse(0);
        Map<LocalDate, Integer> allocations = new HashMap<>();
        Map<LocalDate, Integer> usage = new HashMap<>();

        if (annual.isPresent()) {
            var monthlyQuotas = monthlyQuotaRepository
                    .findByAnnualOvertimeQuota_QuotaYearOrderByOvertimeMonthAsc(year);
            for (var quota : monthlyQuotas) {
                allocations.put(quota.getOvertimeMonth(), quota.getAllocatedSeats());
            }
            LocalDate start = LocalDate.of(year, 1, 1);
            LocalDate end = LocalDate.of(year, 12, 31);
            for (var row : overtimeRepository.countUsageByMonth(start, end)) {
                usage.put(row.getOvertimeMonth(), Math.toIntExact(row.getUsedSeats()));
            }
        }

        int totalAllocated = 0;
        int totalUsed = 0;
        List<MonthlyOvertimeQuotaResponseDto> months = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            LocalDate date = LocalDate.of(year, month, 1);
            int allocated = allocations.getOrDefault(date, 0);
            int used = usage.getOrDefault(date, 0);
            totalAllocated += allocated;
            totalUsed += used;
            months.add(MonthlyOvertimeQuotaResponseDto.builder()
                    .month(month)
                    .allocatedSeats(allocated)
                    .usedSeats(used)
                    .remainingSeats(Math.max(0, allocated - used))
                    .build());
        }
        return OvertimeQuotaResponseDto.builder()
                .year(year)
                .configured(annual.isPresent())
                .totalSeats(totalSeats)
                .unallocatedSeats(totalSeats - totalAllocated)
                .usedSeats(totalUsed)
                .months(months)
                .build();
    }

    @Override
    public void validateSeatAvailability(List<LocalDate> requestedDates, LocalDate currentOvertimeMonth) {
        if (requestedDates.isEmpty()) {
            throw new ConflictException("Select at least one month.");
        }

        int year = requestedDates.getFirst().getYear();
        List<Integer> requestedMonths = new ArrayList<>();
        for (LocalDate date : requestedDates) {
            if (date.getYear() != year || date.getDayOfMonth() != 1) {
                throw new ConflictException("Use the first day of each month in the same year.");
            }
            // An edit that stays in its original month already occupies a seat.
            if (!date.equals(currentOvertimeMonth)) {
                requestedMonths.add(date.getMonthValue());
            }
        }

        var plan = getQuotaByYear(year);
        if (!plan.isConfigured()) {
            throw new ConflictException("Configure the overtime quota for " + year + " first.");
        }
        List<Integer> fullMonths = new ArrayList<>();
        for (var month : plan.getMonths()) {
            if (requestedMonths.contains(month.getMonth()) && month.getRemainingSeats() == 0) {
                fullMonths.add(month.getMonth());
            }
        }
        if (!fullMonths.isEmpty()) {
            throw new ConflictException("No seats available for the selected months.");
        }
    }
}
