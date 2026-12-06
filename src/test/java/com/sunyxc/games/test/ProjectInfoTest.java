/*
 * 贡献说明：本文件由本人独立编写（AI 仅负责讲解），详见 docs/ATTRIBUTION.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.ProjectInfo;

/**
 * ProjectInfo 单元测试：验证项目名、作者、学号、版本号是否完整。
 * 本文件由本人编写，AI 负责讲解与代码审查。
 */
public final class ProjectInfoTest {

    @Test
    public void projectNameIsNotEmpty() {
        Assert.assertNotNull(ProjectInfo.PROJECT_NAME);
        Assert.assertFalse(ProjectInfo.PROJECT_NAME.isEmpty());
    }

    @Test
    public void authorLineContainsNameAndStudentId() {
        String line = ProjectInfo.authorLine();
        Assert.assertTrue(line.contains(ProjectInfo.AUTHOR));
        Assert.assertTrue(line.contains(ProjectInfo.STUDENT_ID));
    }

    @Test
    public void versionLineContainsNameAndVersion() {
        String line = ProjectInfo.versionLine();
        Assert.assertTrue(line.contains(ProjectInfo.PROJECT_NAME));
        Assert.assertTrue(line.contains(ProjectInfo.VERSION));
    }
}