package uk.anbu.spring.sample.petclinic.lib;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;

public class ResettableGlobalUtcClock implements GlobalUtcClock {
	private final Clock clock;

	public ResettableGlobalUtcClock(Clock clock) {
		this.clock = requireUtc(clock);
	}

	public ResettableGlobalUtcClock(LocalDate date, LocalTime time) {
		LocalDateTime localDateTime = LocalDateTime.of(date, time);
		Instant fixedInstant = localDateTime.toInstant(ZoneOffset.UTC);
		this.clock = Clock.fixed(fixedInstant, ZoneOffset.UTC);
	}

	private static Clock requireUtc(Clock clock) {
		if ("UTC".equals(clock.getZone().getId()) || "Z".equals(clock.getZone().getId())) {
			return clock;
		} else {
			throw new IllegalArgumentException("Cock has to be UTC zone Id. Found " + clock.getZone().getId());
		}
	}

	@Override
	public Instant instant() {
		return clock.instant();
	}

	@Override
	public LocalDate currentDate() {
		return LocalDate.ofInstant(clock.instant(), clock.getZone());
	}

	@Override
	public LocalDateTime currentTimestamp() {
		return LocalDateTime.ofInstant(clock.instant(), clock.getZone());
	}
}
