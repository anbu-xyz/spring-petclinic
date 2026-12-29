package uk.anbu.spring.sample.petclinic.ui;

import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Message lookup for JTE templates, in the locale of the current request.
 */
public final class Messages {

	/*
	 * Mutability exception (infrastructure): JTE templates call these static methods,
	 * so Spring cannot inject the message source through a constructor. It is
	 * replaced as a whole and volatile, so request threads see the latest one.
	 */
	private static volatile MessageSource source;

	private Messages() {
	}

	public static void use(MessageSource messageSource) {
		source = messageSource;
	}

	public static String get(String code) {
		return source.getMessage(code, null, code, LocaleContextHolder.getLocale());
	}

	public static String get(MessageSourceResolvable error) {
		return source.getMessage(error, LocaleContextHolder.getLocale());
	}
}
