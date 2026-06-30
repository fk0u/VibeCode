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
public final class GitRepositoryImpl_Factory implements Factory<GitRepositoryImpl> {
  @Override
  public GitRepositoryImpl get() {
    return newInstance();
  }

  public static GitRepositoryImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static GitRepositoryImpl newInstance() {
    return new GitRepositoryImpl();
  }

  private static final class InstanceHolder {
    static final GitRepositoryImpl_Factory INSTANCE = new GitRepositoryImpl_Factory();
  }
}
