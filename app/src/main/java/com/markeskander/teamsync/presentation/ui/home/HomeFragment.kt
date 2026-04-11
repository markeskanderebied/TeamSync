package com.markeskander.teamsync.presentation.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.markeskander.teamsync.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate (load) the XML layout file for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find the button from our layout by its ID
        val workspacesButton = view.findViewById<Button>(R.id.workspacesButton)

        // Set a click listener on the button
        workspacesButton.setOnClickListener {
            // Use the NavController to navigate using the action ID from nav_graph.xml
            findNavController().navigate(R.id.action_homeFragment_to_workspaceListFragment)
        }
    }
}