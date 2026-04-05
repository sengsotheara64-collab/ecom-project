package com.ecomerce.ui.home.viewpager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.ecomerce.ui.cosmetic.CosmeticFragment
import com.ecomerce.ui.electronic.ElectronicFragment
import com.ecomerce.ui.fashion.FashionFragment
import com.ecomerce.ui.household.HouseholdFragment
import com.ecomerce.ui.man.ManFragment
import com.ecomerce.ui.newest.NewestFragment
import com.ecomerce.ui.woman.WomanFragment

class ViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int = 7

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> NewestFragment()
        1 -> ManFragment()
        2 -> WomanFragment()
        3 -> FashionFragment()
        4 -> ElectronicFragment()
        5 -> HouseholdFragment()
        6 -> CosmeticFragment()
        else -> NewestFragment()
    }
}