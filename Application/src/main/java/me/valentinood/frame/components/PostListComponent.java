package me.valentinood.frame.components;

import me.valentinood.frame.components.renderers.PostListRenderer;
import me.valentinood.model.Post;
import me.valentinood.repository.IPostRepository;

import javax.swing.*;

public class PostListComponent extends JList<Post> {
    private static final int BATCH_SIZE = 10;

    private final transient IPostRepository postRepository;
    private final DefaultListModel<Post> listModel;

    public PostListComponent(IPostRepository postRepository) {
        super();
        this.postRepository = postRepository;
        this.listModel = new DefaultListModel<>();

        setCellRenderer(new PostListRenderer());
        setModel(listModel);
    }

    public void loadBatch() {
        listModel.clear();

        // TODO: find a way to update the list without having to repopulate it entirely

        for (Post post : postRepository.getBatch(listModel.getSize(), Integer.MAX_VALUE /* BATCH_SIZE */)) {
            listModel.addElement(post);
        }
    }
}
