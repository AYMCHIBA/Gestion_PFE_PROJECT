package gestion.pfe.service;

import java.util.Properties;

public interface IConfigManager {
    Properties getProperties();
    void load();
    void save();
}
