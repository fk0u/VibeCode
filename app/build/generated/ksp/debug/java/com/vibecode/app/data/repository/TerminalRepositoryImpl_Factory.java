package com.vibecode.app.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class TerminalRepositoryImpl_Factory implements Factory<TerminalRepositoryImpl> {
  @Override
  public TerminalRepositoryImpl get() {
    return newInstance();
  }

  public static TerminalRepositoryImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static TerminalRepositoryImpl newInstance() {
    return new TerminalRepositoryImpl();
  }

  private static final class InstanceHolder {
    static final TerminalRepositoryImpl_Factory INSTANCE = new TerminalRepositoryImpl_Factory();
  }
}
