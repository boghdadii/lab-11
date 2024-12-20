//package backend;
//
//import backend.search.SearchService;
//import backend.user.ControlUser;
//import backend.user.User;
//
//import javax.swing.*;
//import javax.swing.event.DocumentEvent;
//import javax.swing.event.DocumentListener;
//import java.awt.*;
//import java.util.List;
//import java.util.Objects;
//
//public class SearchBar extends JPanel {
//    private SearchService searchService;
//    private JTextField searchField;
//    private JPopupMenu popupMenu;
//    private List<Object> searchResults;
//
//    public SearchBar(ControlUser controlUser) {
//        searchService=new SearchService(controlUser);
//        setLayout(new BorderLayout());
//        searchField = new JTextField(20);
//        searchResults=searchService.searchUsersAndGroupsByName(searchField.getText());
//        searchField.getDocument().addDocumentListener(new DocumentListener() {
//            @Override
//            public void insertUpdate(DocumentEvent e) {
//                updatePopupMenu();
//            }
//
//            @Override
//            public void removeUpdate(DocumentEvent e) {
//                updatePopupMenu();
//            }
//
//            @Override
//            public void changedUpdate(DocumentEvent e) {
//                updatePopupMenu();
//            }
//
//            private void updatePopupMenu() {
//                String text = searchField.getText().trim();
//                popupMenu.removeAll();
//
//                if (!text.isEmpty()) {
//                    for (Object result : searchResults) {
//                        if (result instanceof User && ((User) result).getUserId().toLowerCase().contains(text.toLowerCase())) {
//                            JMenuItem menuItem = new JMenuItem(((User) result).getUserId());
//                            popupMenu.add(menuItem);
//                        }
////                        else if (result instanceof Group && ((Group) result).getName().toLowerCase().contains(text.toLowerCase())) {
////                            JMenuItem menuItem = new JMenuItem(((Group) result).getName());
////                            popupMenu.add(menuItem);
////                        }
//                    }
//                    popupMenu.show(searchField, 0, searchField.getHeight());
//                } else {
//                    popupMenu.setVisible(false);
//                }
//            }
//        });
//
//        popupMenu = new JPopupMenu();
//        add(searchField, BorderLayout.CENTER);
//    }
//}