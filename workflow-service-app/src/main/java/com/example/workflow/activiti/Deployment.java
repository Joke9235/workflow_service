package com.example.workflow.activiti;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import org.activiti.engine.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 定时扫描部署目录，自动部署 BPMN 流程定义。
 * <p>
 * 文件命名规则: {deploymentName}_v{version}.bpmn20.xml
 * 例: leaveRequest_v1.bpmn20.xml
 * <p>
 * 部署完成后自动删除源文件。
 */
@Component
public class Deployment {

    private static final Logger logger = LoggerFactory.getLogger(Deployment.class);

    @Autowired
    private RepositoryService repositoryService;

    /**
     * 每分钟扫描一次 {tmpdir}/deployment 目录
     */
    @Scheduled(fixedRate = 1000 * 60 * 1)
    public void deploy() {
        logger.info("开始扫描部署流程...");
        String deploymentDir = System.getProperty("user.dir") + File.separator + "deployment";
        logger.info("扫描路径: {}", deploymentDir);

        File dir = new File(deploymentDir);
        if (!dir.exists()) {
            dir.mkdirs();
            return;
        }

        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            return;
        }

        for (File file : files) {
            String fileName = file.getName();
            if (!StrUtil.endWith(fileName, ".bpmn20.xml")) {
                continue;
            }

            // 解析文件名: {deploymentName}_v{version}.bpmn20.xml
            String deploymentName = fileName.substring(0, fileName.indexOf("_"));
            Integer deploymentVersion;
            try {
                deploymentVersion = Integer.parseInt(
                        fileName.substring(fileName.indexOf("_") + 2, fileName.indexOf(".")));
            } catch (Exception e) {
                logger.warn("文件名格式不正确，跳过: {}", fileName);
                continue;
            }

            try {
                String bpmnContent = FileUtil.readString(file, "UTF-8");
                repositoryService.createDeployment()
                        .name(deploymentName)
                        .addString(fileName, bpmnContent)
                        .enableDuplicateFiltering()
                        .deploy();
                logger.info("流程部署成功: name={}, version={}", deploymentName, deploymentVersion);
            } catch (Exception e) {
                logger.error("流程部署失败: name={}, version={}", deploymentName, deploymentVersion, e);
            }

            file.delete();
        }
    }
}
