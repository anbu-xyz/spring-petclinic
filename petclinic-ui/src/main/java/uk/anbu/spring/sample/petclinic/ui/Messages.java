package uk.anbu.spring.sample.petclinic.ui;

import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.i18n.LocaleContextHolder;

/**
 * Message lookup for JTE templates, in the locale of the current request.
 */
public final class Messages {

	private static MessageSource source;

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
