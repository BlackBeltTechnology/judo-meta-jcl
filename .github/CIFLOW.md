# Development Version and Branch Handling

This document describes the branching strategy, version numbering policy, CI/CD workflow, and development guidelines for judo-meta-jcl.

## Branches

The project follows a **GitFlow**-based branching model. Each branch type has a specific role in the development lifecycle:

| Branch Pattern | Purpose | Base Branch |
|---------------|---------|-------------|
| `develop` | Latest development sources for the active version | — |
| `feature/JNG-NUMBER_summary` | New feature development | `develop` |
| `(release/)X.Y.Z` | Release stabilization (`release/` prefix reserved for CI) | `develop` |
| `bugfix/JNG-NUMBER_summary` | Fixes for issues found during release testing | release branch |
| `support/JNG-NUMBER_summary` | Minor changes to a previous release | release branch |
| `master` | Latest released sources of the active version | — |
| `hotfix/JNG-NUMBER_summary` | Critical fixes applied to both master and release | `master` |

### Branch Flow

The following diagram shows how branches interact during a typical development cycle, from feature development through release and hotfix:

```mermaid
gitGraph
    commit id: "init"
    branch develop order: 1
    commit id: "dev-start"

    branch feature/JNG-1 order: 2
    commit id: "JNG-1 work"
    commit id: "JNG-1 done"
    checkout develop
    merge feature/JNG-1 id: "merge JNG-1"

    branch feature/JNG-2 order: 3
    commit id: "JNG-2 work"
    checkout develop
    merge feature/JNG-2 id: "merge JNG-2"

    branch release/1.0-beta1 order: 4
    commit id: "stabilize 1.0"

    branch bugfix/JNG-4 order: 5
    commit id: "fix JNG-4"
    checkout release/1.0-beta1
    merge bugfix/JNG-4 id: "merge fix"
    commit id: "release-ready"

    checkout develop
    merge release/1.0-beta1 id: "merge release to dev"

    checkout master
    merge release/1.0-beta1 id: "release 1.0"

    branch hotfix/JNG-6 order: 6
    commit id: "hotfix JNG-6"
    checkout master
    merge hotfix/JNG-6 id: "apply hotfix"
    checkout develop
    merge hotfix/JNG-6 id: "hotfix to dev"
```

## Version Numbers

Versions follow **semantic versioning** with branch-specific rules for when to increment each component:

| Situation | Version Change | Example |
|-----------|---------------|---------|
| Starting a `feature/` branch | No change | Inherits from `develop` |
| Starting a `release/` branch | Bump 2nd number on `develop` | `1.1.0` → `1.2.0` on develop |
| `bugfix/` branch on release | No change | Applied before release is finalized |
| Starting a `support/` branch | Bump 3rd number | `1.0.0` → `1.0.1` |
| Starting a `hotfix/` branch | Bump 4th number | `1.0.0.0` → `1.0.0.1` |

### CI Version Calculation

During CI builds, versions are computed dynamically based on the branch context:

- **develop / increment branches:** Version becomes `major.minor.qualifier.date_commitId_branchName`
  - Example: `1.0.1-SNAPSHOT` on develop at commit 40 → `1.0.1.develop_40`
- **master / release branches:** Version is taken directly from `pom.xml` without `-SNAPSHOT`

## GitHub Actions CI/CD Workflows

The CI/CD pipeline consists of four interconnected GitHub Actions workflows that handle building, merging, releasing, and version management.

### build.yml — Main Build Pipeline

This workflow triggers on pushes to `develop` and pull requests targeting `develop`, `master`, `increment/*`, or `release/*` branches.

```mermaid
flowchart TD
    START["Push to develop<br/>or PR to develop/master/<br/>increment/release"]
    START --> BRANCH_CHECK{Branch type?}

    BRANCH_CHECK -->|master, release/*| VERSION_RELEASE["Set version from pom.xml<br/>(strip -SNAPSHOT)"]
    BRANCH_CHECK -->|develop, increment/*| VERSION_DEV["Set version:<br/>major.minor.qual.date_commitId_branch"]

    VERSION_RELEASE --> BUILD["Build & Deploy<br/>to Nexus"]
    VERSION_DEV --> BUILD

    BUILD --> TAG["Create git tag<br/>v&lt;version&gt;"]

    TAG --> IS_MERGE{increment/* or<br/>release/* branch?}
    IS_MERGE -->|Yes| MERGE_TAG["Create tag<br/>merge-pr/&lt;version&gt;"]
    MERGE_TAG --> TRIGGER_MERGE["Trigger<br/>merge-pr-tagged.yml"]

    IS_MERGE -->|No| IS_DEVELOP{develop branch?}
    IS_DEVELOP -->|Yes| CHANGELOG["Build changelog"]
    CHANGELOG --> PRERELEASE["Create GitHub<br/>prerelease"]
    IS_DEVELOP -->|No| DONE["Done"]
```

### merge-pr-tagged.yml — Pull Request Merge Handler

Triggered when a `merge-pr/*` tag is pushed. Decides whether to merge to `master` (release) or squash to `develop` (increment).

```mermaid
flowchart TD
    START["Push on merge-pr/* tag"]
    START --> GET_VERSION["Extract version<br/>from tag name"]
    GET_VERSION --> CHECK{Version format?}

    CHECK -->|"major.minor.qualifier<br/>(release)"| MERGE_MASTER["Merge PR to master"]
    MERGE_MASTER --> TRIGGER_RELEASE["Trigger<br/>create-release-on-master.yml"]

    CHECK -->|"Other format<br/>(increment)"| SQUASH_DEVELOP["Squash PR to develop"]
    SQUASH_DEVELOP --> TRIGGER_BUILD["Trigger build.yml"]

    TRIGGER_RELEASE --> CLEANUP["Delete merge-pr/&lt;version&gt; tag"]
    TRIGGER_BUILD --> CLEANUP
```

### create-release-on-master.yml — Release Publisher

Triggered when a commit lands on `master`. Creates an official GitHub release with a generated changelog.

```mermaid
flowchart TD
    START["Push on master branch"]
    START --> GET_VERSION["Get version from tag"]
    GET_VERSION --> CHANGELOG["Build changelog"]
    CHANGELOG --> RELEASE["Create GitHub release<br/>(latest) with changelog"]
```

### release.yml — Release Initiator

Manually triggered workflow that starts a release cycle by creating pull requests for both the release version and the next development version.

```mermaid
flowchart TD
    START["Manual trigger<br/>with version input"]
    START --> CHECK{Given version?}

    CHECK -->|"'auto'"| AUTO["Set release version<br/>from pom.xml<br/>(strip -SNAPSHOT)"]
    CHECK -->|"specific version"| SPECIFIC["Set release version<br/>to given value"]

    AUTO --> NEXT["Set next version =<br/>release qualifier + 1"]
    SPECIFIC --> NEXT

    NEXT --> PR_MASTER["Create PR → master<br/>with release version"]
    NEXT --> PR_DEVELOP["Create PR → develop<br/>with next version"]

    PR_MASTER --> BUILD_1["Trigger build.yml"]
    PR_DEVELOP --> BUILD_2["Trigger build.yml"]
```

### Workflow Interaction Overview

```mermaid
graph LR
    BUILD["build.yml"]
    MERGE["merge-pr-tagged.yml"]
    RELEASE_MASTER["create-release-on-master.yml"]
    RELEASE_MANUAL["release.yml<br/>(manual)"]

    RELEASE_MANUAL -->|"creates PRs"| BUILD
    BUILD -->|"tags merge-pr/*"| MERGE
    MERGE -->|"merges to master"| RELEASE_MASTER
    MERGE -->|"squash to develop"| BUILD
```

## Development Guidelines

For issue tracking, the project uses [JIRA](https://blackbelt.atlassian.net/jira/dashboards).

> **Important:** Every commit must include a JIRA ticket number. Use the format `JNG-xxx` in your commit messages and pull request titles.
