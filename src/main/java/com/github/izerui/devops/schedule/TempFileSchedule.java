package com.github.izerui.devops.schedule;

import com.github.izerui.devops.context.DevopsProperties;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

@Component
public class TempFileSchedule {

    @Autowired
    private DevopsProperties properties;

    @Scheduled(cron = "0 0 3 * * ?")
    public void deleteTmp() throws IOException {
        FileUtils.deleteDirectory(new File(properties.getTmpdir()));
    }
}
