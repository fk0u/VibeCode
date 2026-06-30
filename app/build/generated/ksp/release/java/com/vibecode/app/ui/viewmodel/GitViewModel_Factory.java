package com.vibecode.app.ui.viewmodel;

import com.vibecode.app.domain.repository.GitRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class GitViewModel_Factory implements Factory<GitViewModel> {
  private final Provider<GitRepository> gitRepositoryProvider;

  public GitViewModel_Factory(Provider<GitRepository> gitRepositoryProvider) {
    this.gitRepositoryProvider = gitRepositoryProvider;
  }

  @Override
  public GitViewModel get() {
    return newInstance(gitRepositoryProvider.get());
  }

  public static GitViewModel_Factory create(Provider<GitRepository> gitRepositoryProvider) {
    return new GitViewModel_Factory(gitRepositoryProvider);
  }

  public static GitViewModel newInstance(GitRepository gitRepository) {
    return new GitViewModel(gitRepository);
  }
}
