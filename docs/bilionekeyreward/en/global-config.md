---
title: Global Configuration
id: global-config
order: 5
---

# Global Configuration

All paths are relative to `plugins/BiliOneKeyReward/`.

| File | Purpose |
| --- | --- |
| `config.yml` | Database, [login polling](login.md) and [video rewards](rewards.md) |
| `menus/login.yml` | [Login menu](menu-config.md) layout and items |
| `lang.yml` | Login, configuration reload, lookup and rate limit messages |

All three files support automatic reload. Reopen the menu to see changes. Restart the server to change the database connection.

## Database

The example uses a placeholder password.

```yaml
database:
  enable: false
  host: localhost
  port: 3306
  user: root
  password: 'replace-me'
  database: minecraft
```

The default is `data.db` in the plugin folder. For MySQL, create the database, set `enable: true` and supply the host, port, credentials and database name. Back up and migrate previous claims before switching.

## Messages

In `lang.yml`, `{prefix}` inserts the prefix. Use `{userID}` in `login.true` and `{fileName}` in `reload`. Check `getBvidFalse` for unconfigured videos and `getUserFalse` for verification errors. Edit the video's `deny.received` for repeat claims.
