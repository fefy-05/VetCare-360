package com.vetcare360.config;
import java.util.Locale;
import org.springframework.context.annotation.*;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.i18n.*;
@Configuration
public class LocaleConfig implements WebMvcConfigurer {
 @Bean public LocaleResolver localeResolver(){
  SessionLocaleResolver resolver=new SessionLocaleResolver();
  resolver.setDefaultLocale(Locale.forLanguageTag("es")); return resolver;
 }
 @Override public void addInterceptors(InterceptorRegistry registry){
  LocaleChangeInterceptor interceptor=new LocaleChangeInterceptor();
  interceptor.setParamName("lang"); registry.addInterceptor(interceptor);
 }
}
