package org.example.plugin.Megawalls.Classes;


/// Interface for any megawalls class
public interface IMWClass {
    

    public String getClassName();

    /// This method should return the relevant image path
    /// starting from "Common/UI/Custom/Megawalls"
    /// that should be used as the classes thumbnail.
    /// 
    /// For example, if I have a PNG called "thumbnail.png"
    /// in the directory "src/main/resources/Common/UI/Custom/Megawalls"
    /// then this function should return "thumbnail.png"
    public String getClassThumbnail();

}
