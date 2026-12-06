package markor.ui

import markor.mvp.LocalMarkorMvpController
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.DefaultListModel
import javax.swing.JButton
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSplitPane
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.ListSelectionModel
import javax.swing.SwingUtilities
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener
import javax.swing.JEditorPane

fun main(args: Array<String>) {
    val startFolder = resolveInitialFolder(args)
    SwingUtilities.invokeLater {
        MarkorWin11Window(startFolder).isVisible = true
    }
}

private fun resolveInitialFolder(args: Array<String>): Path {
    if (args.isNotEmpty()) {
        val candidate = Paths.get(args[0])
        if (Files.exists(candidate) && Files.isDirectory(candidate)) {
            return candidate
        }
    }
    val userHome = System.getProperty("user.home") ?: "."
    val docs = Paths.get(userHome, "Documents")
    return if (Files.exists(docs) && Files.isDirectory(docs)) docs else Paths.get(userHome)
}

private class MarkorWin11Window(
    initialFolder: Path
) : JFrame("Markor-win — Windows 11") {

    private val controller = LocalMarkorMvpController()
    private val filesPresenter = FilesPresenter(controller, initialFolder)
    private val editorPresenter = EditorPresenter(controller)

    private var updatingEditorText = false

    private val pathLabel = JLabel()
    private val statusLabel = JLabel("Ready")
    private val searchField = JTextField(16)
    private val listModel = DefaultListModel<FileEntryItem>()
    private val entryList = JList(listModel)
    private val emptyOrErrorBanner = JLabel()

    private val fileTitleLabel = JLabel("No file open")
    private val saveButton = JButton("Save")
    private val modeToggleButton = JButton("Preview")
    private val editorArea = JTextArea()
    private val previewArea = JEditorPane().apply { contentType = "text/html"; isEditable = false }
    private val editorCardPanel = JPanel(BorderLayout())

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        preferredSize = Dimension(1080, 700)
        layout = BorderLayout(8, 8)

        add(buildTopBar(), BorderLayout.NORTH)
        add(buildMainSplitPane(), BorderLayout.CENTER)
        add(buildBottomStatusBar(), BorderLayout.SOUTH)

        wireEvents()
        refreshFilesView()
        refreshEditorView()

        pack()
        setLocationRelativeTo(null)
    }

    private fun buildTopBar(): JPanel {
        val navPanel = JPanel(FlowLayout(FlowLayout.LEFT, 6, 6))
        val filesBtn = JButton("Files")
        val todoBtn = JButton("To-Do")
        val quickNoteBtn = JButton("QuickNote")
        val moreBtn = JButton("More")

        filesBtn.addActionListener {
            filesPresenter.selectTab(NavTab.FILES)
            refreshFilesView()
        }
        todoBtn.addActionListener {
            filesPresenter.selectTab(NavTab.TODO)
            val todoFile = filesPresenter.state.currentFolder.resolve("todo.txt")
            ensureFileAndOpen(todoFile, "# TODO\n")
            refreshFilesView()
        }
        quickNoteBtn.addActionListener {
            filesPresenter.selectTab(NavTab.QUICK_NOTE)
            val quickNoteFile = filesPresenter.state.currentFolder.resolve("QuickNote.md")
            ensureFileAndOpen(quickNoteFile, "# QuickNote\n\n")
            refreshFilesView()
        }
        moreBtn.addActionListener {
            filesPresenter.selectTab(NavTab.MORE)
            refreshFilesView()
            showMoreDialog()
        }

        navPanel.add(filesBtn)
        navPanel.add(todoBtn)
        navPanel.add(quickNoteBtn)
        navPanel.add(moreBtn)
        return navPanel
    }

    private fun buildMainSplitPane(): JSplitPane {
        val leftPanel = JPanel(BorderLayout(4, 4))
        leftPanel.border = BorderFactory.createEmptyBorder(4, 8, 4, 4)

        val folderControls = JPanel(BorderLayout(4, 4))
        val upButton = JButton("Up")
        upButton.addActionListener {
            filesPresenter.navigateUp()
            refreshFilesView()
        }
        folderControls.add(upButton, BorderLayout.WEST)
        folderControls.add(pathLabel, BorderLayout.CENTER)
        folderControls.add(searchField, BorderLayout.EAST)

        entryList.selectionMode = ListSelectionModel.SINGLE_SELECTION
        entryList.setCellRenderer { _, value, _, _, _ ->
            val prefix = if (value.isDirectory) "[DIR] " else "[FILE] "
            JLabel(prefix + value.name).apply {
                border = BorderFactory.createEmptyBorder(3, 6, 3, 6)
            }
        }

        emptyOrErrorBanner.isVisible = false
        emptyOrErrorBanner.border = BorderFactory.createEmptyBorder(4, 6, 4, 6)

        val leftCenter = JPanel(BorderLayout())
        leftCenter.add(emptyOrErrorBanner, BorderLayout.NORTH)
        leftCenter.add(JScrollPane(entryList), BorderLayout.CENTER)

        leftPanel.add(folderControls, BorderLayout.NORTH)
        leftPanel.add(leftCenter, BorderLayout.CENTER)

        val rightPanel = JPanel(BorderLayout(4, 4))
        rightPanel.border = BorderFactory.createEmptyBorder(4, 4, 4, 8)

        val editorHeader = JPanel(BorderLayout(6, 4))
        val rightActions = JPanel(FlowLayout(FlowLayout.RIGHT, 6, 0))
        rightActions.add(saveButton)
        rightActions.add(modeToggleButton)
        editorHeader.add(fileTitleLabel, BorderLayout.WEST)
        editorHeader.add(rightActions, BorderLayout.EAST)

        editorArea.font = Font(Font.MONOSPACED, Font.PLAIN, 14)
        editorArea.lineWrap = true
        editorArea.wrapStyleWord = true

        previewArea.font = Font(Font.SANS_SERIF, Font.PLAIN, 14)
        previewArea.isEditable = false

        editorCardPanel.add(JScrollPane(editorArea), BorderLayout.CENTER)

        rightPanel.add(editorHeader, BorderLayout.NORTH)
        rightPanel.add(editorCardPanel, BorderLayout.CENTER)

        val splitPane = JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel)
        splitPane.dividerLocation = 380
        return splitPane
    }

    private fun buildBottomStatusBar(): JPanel {
        val bottom = JPanel()
        bottom.layout = BoxLayout(bottom, BoxLayout.X_AXIS)
        bottom.border = BorderFactory.createEmptyBorder(0, 8, 6, 8)
        bottom.add(statusLabel)
        return bottom
    }

    private fun wireEvents() {
        searchField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = onSearchChanged()
            override fun removeUpdate(e: DocumentEvent?) = onSearchChanged()
            override fun changedUpdate(e: DocumentEvent?) = onSearchChanged()
        })

        entryList.addListSelectionListener { event ->
            if (!event.valueIsAdjusting) {
                val selected = entryList.selectedValue ?: return@addListSelectionListener
                if (selected.isDirectory) {
                    filesPresenter.openFolder(selected.path)
                    refreshFilesView()
                } else {
                    editorPresenter.openDocument(selected.path)
                    refreshEditorView()
                }
            }
        }

        editorArea.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = onEditorChanged()
            override fun removeUpdate(e: DocumentEvent?) = onEditorChanged()
            override fun changedUpdate(e: DocumentEvent?) = onEditorChanged()
        })

        saveButton.addActionListener {
            editorPresenter.saveCurrentDocument()
            refreshEditorView()
            refreshFilesView()
        }

        modeToggleButton.addActionListener {
            val nextMode = if (editorPresenter.state.mode == EditorViewMode.EDIT) {
                EditorViewMode.PREVIEW
            } else {
                EditorViewMode.EDIT
            }
            editorPresenter.switchMode(nextMode)
            refreshEditorView()
        }
    }

    private fun onSearchChanged() {
        filesPresenter.updateSearchQuery(searchField.text)
        refreshFilesView()
    }

    private fun onEditorChanged() {
        if (updatingEditorText) return
        editorPresenter.updateText(editorArea.text)
        refreshEditorDirtyIndicator()
    }

    private fun ensureFileAndOpen(file: Path, defaultContent: String) {
        if (!Files.exists(file)) {
            file.parent?.let { Files.createDirectories(it) }
            Files.writeString(file, defaultContent)
        }
        editorPresenter.openDocument(file)
        refreshEditorView()
    }

    private fun showMoreDialog() {
        val currentFolder = filesPresenter.state.currentFolder
        val option = JOptionPane.showOptionDialog(
            this,
            "Current folder: $currentFolder\nChoose another local notebook folder?",
            "More / Settings",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            arrayOf("Choose Folder", "Close"),
            "Close"
        )
        if (option == 0) {
            val chooser = JFileChooser(currentFolder.toFile()).apply {
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            }
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                filesPresenter.openFolder(chooser.selectedFile.toPath())
                refreshFilesView()
            }
        }
    }

    private fun refreshFilesView() {
        val state = filesPresenter.state
        pathLabel.text = "${state.activeTab.name} — ${state.currentFolder}"

        listModel.clear()
        state.entries.forEach { listModel.addElement(it) }

        when {
            state.errorMessage != null -> {
                emptyOrErrorBanner.text = state.errorMessage
                emptyOrErrorBanner.isVisible = true
            }
            state.isEmptyFolder -> {
                emptyOrErrorBanner.text = "This folder has no files or subfolders yet."
                emptyOrErrorBanner.isVisible = true
            }
            else -> {
                emptyOrErrorBanner.text = ""
                emptyOrErrorBanner.isVisible = false
            }
        }
    }

    private fun refreshEditorView() {
        val state = editorPresenter.state
        val doc = state.document

        updatingEditorText = true
        try {
            if (doc == null) {
                fileTitleLabel.text = "No file open"
                editorArea.text = ""
                editorArea.isEnabled = false
                saveButton.isEnabled = false
                modeToggleButton.isEnabled = false
            } else {
                val dirtyMark = if (doc.hasUnsavedChanges) " *" else ""
                fileTitleLabel.text = "${doc.path.fileName}$dirtyMark"
                if (editorArea.text != doc.currentText) {
                    editorArea.text = doc.currentText
                }
                editorArea.isEnabled = true
                saveButton.isEnabled = true
                modeToggleButton.isEnabled = true
            }

            previewArea.text = state.previewText
            modeToggleButton.text = if (state.mode == EditorViewMode.EDIT) "Preview" else "Edit"

            editorCardPanel.removeAll()
            val activeComponent = if (state.mode == EditorViewMode.EDIT) {
                JScrollPane(editorArea)
            } else {
                JScrollPane(previewArea)
            }
            editorCardPanel.add(activeComponent, BorderLayout.CENTER)
            editorCardPanel.revalidate()
            editorCardPanel.repaint()
        } finally {
            updatingEditorText = false
        }

        statusLabel.text = state.errorMessage ?: state.statusMessage ?: "Ready"
    }

    private fun refreshEditorDirtyIndicator() {
        val doc = editorPresenter.state.document ?: return
        val dirtyMark = if (doc.hasUnsavedChanges) " *" else ""
        fileTitleLabel.text = "${doc.path.fileName}$dirtyMark"
    }
}